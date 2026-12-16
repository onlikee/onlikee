package com.onlikee.module.auth.service;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthCookieService {

    private static final String AUTH_COOKIE = "auth_token";
    private static final String LOGIN_COOKIE = "logged_in";
    private static final String SAME_SITE = "Lax";
    private static final boolean SECURE = false;
    private static final String PATH = "/";
    private static final long MAX_AGE_SECONDS = 60L * 60 * 24 * 7;

    // 前端只读取登录标记来决定是否查询当前用户，认证凭证保持 HttpOnly。
    public void writeToken(HttpServletResponse response, String token) {
        writeCookie(response, AUTH_COOKIE, token, true, MAX_AGE_SECONDS);
        writeCookie(response, LOGIN_COOKIE, "1", false, MAX_AGE_SECONDS);
    }

    // 同时清除凭证和标记，避免退出后仍然请求 /auth/me。
    public void clearToken(HttpServletResponse response) {
        writeCookie(response, AUTH_COOKIE, "", true, 0);
        writeCookie(response, LOGIN_COOKIE, "", false, 0);
    }

    private void writeCookie(HttpServletResponse response, String name, String value, boolean httpOnly, long maxAge) {
        ResponseCookie cookie = ResponseCookie.from(name, value)
                .httpOnly(httpOnly)
                .secure(SECURE)
                .path(PATH)
                .sameSite(SAME_SITE)
                .maxAge(maxAge)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
