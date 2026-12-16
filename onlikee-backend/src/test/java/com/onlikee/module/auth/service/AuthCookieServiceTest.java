package com.onlikee.module.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;

class AuthCookieServiceTest {

    @Test
    // 登录时只有标记可供前端读取，两个 Cookie 同时到期。
    void writeTokenShouldAddExpectedCookieHeader() {
        AuthCookieService authCookieService = new AuthCookieService();
        MockHttpServletResponse response = new MockHttpServletResponse();

        authCookieService.writeToken(response, "jwt-token");

        var cookies = response.getHeaders(HttpHeaders.SET_COOKIE);
        assertEquals(2, cookies.size());
        assertTrue(cookies.getFirst().startsWith("auth_token=jwt-token;"));
        assertTrue(cookies.getFirst().contains("HttpOnly"));
        assertTrue(cookies.getLast().startsWith("logged_in=1;"));
        assertFalse(cookies.getLast().contains("HttpOnly"));
        for (String cookie : cookies) {
            assertTrue(cookie.contains("SameSite=Lax"));
            assertTrue(cookie.contains("Path=/"));
            assertTrue(cookie.contains("Max-Age=604800"));
            assertFalse(cookie.contains("Secure"));
        }
    }

    @Test
    // 清理登录态时应把 Cookie 过期时间设为 0。
    void clearTokenShouldAddExpiredCookieHeader() {
        AuthCookieService authCookieService = new AuthCookieService();
        MockHttpServletResponse response = new MockHttpServletResponse();

        authCookieService.clearToken(response);

        var cookies = response.getHeaders(HttpHeaders.SET_COOKIE);
        assertEquals(2, cookies.size());
        assertTrue(cookies.getFirst().startsWith("auth_token=;"));
        assertTrue(cookies.getFirst().contains("HttpOnly"));
        assertTrue(cookies.getLast().startsWith("logged_in=;"));
        assertFalse(cookies.getLast().contains("HttpOnly"));
        for (String cookie : cookies) {
            assertTrue(cookie.contains("SameSite=Lax"));
            assertTrue(cookie.contains("Path=/"));
            assertTrue(cookie.contains("Max-Age=0"));
        }
    }
}
