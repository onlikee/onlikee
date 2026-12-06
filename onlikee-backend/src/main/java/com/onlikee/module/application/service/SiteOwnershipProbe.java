package com.onlikee.module.application.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;
import org.springframework.web.util.UriUtils;

import com.onlikee.common.exception.BizException;
import com.onlikee.common.exception.ErrorCode;
import com.onlikee.common.util.UrlUtils;

@Service
public class SiteOwnershipProbe {
    private static final Duration TIMEOUT = Duration.ofSeconds(3);

    public String verify(String appUrl, String nickname) {
        boolean bareDomain = !UrlUtils.hasHttpScheme(appUrl);
        URI site = URI.create(bareDomain ? "https://" + appUrl : appUrl);
        // 验证内容必须由填写的站点直接返回，避免代理或重定向改变请求目标。
        try (var client = HttpClient.newBuilder().connectTimeout(TIMEOUT)
                .proxy(HttpClient.Builder.NO_PROXY).followRedirects(HttpClient.Redirect.NEVER).build()) {
            try {
                check(client, verificationUri(site, nickname));
            } catch (IOException ex) {
                if (!bareDomain || Thread.currentThread().isInterrupted()) {
                    throw ex;
                }
                site = URI.create("http://" + appUrl);
                check(client, verificationUri(site, nickname));
            }
            return UrlUtils.normalizeUrl(site.toString());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new BizException(ErrorCode.SITE_VERIFICATION_FAILED);
        } catch (IOException ex) {
            throw new BizException(ErrorCode.SITE_VERIFICATION_FAILED);
        }
    }

    private static URI verificationUri(URI site, String nickname) {
        String path = site.getRawPath();
        String separator = path.endsWith("/") ? "" : "/";
        return URI.create(site.getScheme() + "://" + site.getRawAuthority() + path + separator
                + "onlikee-verify/" + UriUtils.encode(nickname, StandardCharsets.UTF_8));
    }

    private void check(HttpClient client, URI uri) throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(uri).timeout(TIMEOUT).GET().build();
        long deadline = System.nanoTime() + TIMEOUT.toNanos();
        var response = client.send(request, BodyHandlers.ofInputStream());
        try (var body = response.body()) {
            if (response.statusCode() != 200) {
                throw new BizException(ErrorCode.SITE_VERIFICATION_FAILED);
            }
            // JDK 的请求超时截至响应头，读正文只能用本次请求剩余的时间。
            var closeAtDeadline = new FutureTask<Void>(() -> {
                body.close();
                return null;
            });
            CompletableFuture.delayedExecutor(deadline - System.nanoTime(), TimeUnit.NANOSECONDS)
                    .execute(closeAtDeadline);
            try {
                if (!matchesProof(body)) {
                    throw new BizException(ErrorCode.SITE_VERIFICATION_FAILED);
                }
            } finally {
                closeAtDeadline.cancel(false);
            }
        } catch (IOException ex) {
            // 已收到响应头，正文读取失败应直接结束验证。
            throw new BizException(ErrorCode.SITE_VERIFICATION_FAILED);
        }
    }

    private static boolean matchesProof(InputStream body) throws IOException {
        var reader = new BufferedReader(new InputStreamReader(body, StandardCharsets.UTF_8));
        int next;
        do {
            next = reader.read();
        } while (Character.isWhitespace(next));
        for (char expected : "True".toCharArray()) {
            if (next != expected) {
                return false;
            }
            next = reader.read();
        }
        while (Character.isWhitespace(next)) {
            next = reader.read();
        }
        return next == -1;
    }
}
