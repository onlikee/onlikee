package com.onlikee.module.application.service;

import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import com.sun.net.httpserver.HttpServer;
import com.onlikee.common.exception.BizException;
import com.onlikee.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SiteOwnershipProbeTest {
    @Test
    void requestsProofUnderApplicationPathAndRequiresStatus200AndExactBody() throws Exception {
        var loopback = InetAddress.getByName("127.0.0.1");
        var server = HttpServer.create(new InetSocketAddress(loopback, 0), 0);
        var body = new AtomicReference<>("  True\n");
        var status = new java.util.concurrent.atomic.AtomicInteger(200);
        var path = new AtomicReference<String>();
        server.createContext("/", exchange -> {
            path.set(exchange.getRequestMethod() + " " + exchange.getRequestURI());
            byte[] bytes = body.get().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Location", "/redirected");
            exchange.sendResponseHeaders(status.get(), bytes.length);
            try (var out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();
        try {
            SiteOwnershipProbe probe = new SiteOwnershipProbe();
            String host = "127.0.0.1:" + server.getAddress().getPort();
            String url = "http://" + host + "/app/?q=1#entry";
            assertEquals(url, probe.verify(url, "小 猫"));
            assertEquals("GET /app/onlikee-verify/%E5%B0%8F%20%E7%8C%AB", path.get());
            String nestedUrl = "http://" + host + "/apps/my%20app";
            assertEquals(nestedUrl, probe.verify(nestedUrl, "alice"));
            assertEquals("GET /apps/my%20app/onlikee-verify/alice", path.get());
            assertEquals("http://" + host, probe.verify(host, "alice"));
            assertEquals("GET /onlikee-verify/alice", path.get());
            for (String invalid : new String[]{"true", "Tr ue", "True!", "<html>True</html>"}) {
                body.set(invalid);
                assertThrows(BizException.class, () -> probe.verify(url, "alice"));
            }
            body.set("True");
            for (int code : new int[]{302, 404}) {
                status.set(code);
                assertThrows(BizException.class, () -> probe.verify(url, "alice"));
                assertEquals("GET /app/onlikee-verify/alice", path.get());
            }
        } finally {
            server.stop(0);
        }
    }

    @Test
    void doesNotRetryHttpWhenHttpsBodyReadFails() throws Exception {
        var client = mock(HttpClient.class);
        var builder = mock(HttpClient.Builder.class, RETURNS_SELF);
        when(builder.build()).thenReturn(client);
        HttpResponse<InputStream> response = mock();
        var closedBody = InputStream.nullInputStream();
        closedBody.close();
        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn(closedBody);
        when(client.<InputStream>send(any(), any())).thenReturn(response);

        try (var clients = mockStatic(HttpClient.class)) {
            clients.when(HttpClient::newBuilder).thenReturn(builder);
            var failure = assertThrows(BizException.class, () -> new SiteOwnershipProbe().verify("example.com", "alice"));
            assertEquals(ErrorCode.SITE_VERIFICATION_FAILED.getCode(), failure.getCode());
            verify(client).send(any(), any());
        }
    }

    @Test
    void timesOutIfResponseBodyDoesNotFinish() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var releaseBody = new CompletableFuture<Void>();
        server.createContext("/", exchange -> {
            exchange.sendResponseHeaders(200, 0);
            try (var out = exchange.getResponseBody()) {
                out.write("True".getBytes(StandardCharsets.UTF_8));
                out.flush();
                releaseBody.join();
            }
        });
        server.start();
        try {
            String url = "http://127.0.0.1:" + server.getAddress().getPort();
            assertTimeoutPreemptively(Duration.ofSeconds(8),
                    () -> assertThrows(BizException.class, () -> new SiteOwnershipProbe().verify(url, "alice")));
        } finally {
            releaseBody.complete(null);
            server.stop(0);
        }
    }
}
