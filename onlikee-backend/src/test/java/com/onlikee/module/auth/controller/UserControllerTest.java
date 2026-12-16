package com.onlikee.module.auth.controller;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.onlikee.common.exception.BizException;
import com.onlikee.common.exception.ErrorCode;
import com.onlikee.common.exception.GlobalExceptionHandler;
import com.onlikee.module.user.model.entity.UserEntity;
import com.onlikee.module.auth.service.AuthCookieService;
import com.onlikee.module.auth.service.SessionAuthService;

import jakarta.servlet.http.Cookie;

@WebMvcTest(UserController.class)
@Import({ GlobalExceptionHandler.class, AuthCookieService.class })
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SessionAuthService sessionAuthService;

    @MockitoBean
    private CacheManager cacheManager;

    @Test
    // 查询当前用户成功时应返回统一响应结构。
    void meShouldReturnCurrentUserInfo() throws Exception {
        UserEntity user = new UserEntity();
        user.setUuid("user-1");
        user.setNickName("tester");
        user.setEmail("tester@example.com");
        user.setAvatarUrl("https://avatar/tester.png");
        when(sessionAuthService.getCurrentUser("token")).thenReturn(user);

        mockMvc.perform(get("/auth/me").cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isOk())
                .andExpect(cookie().doesNotExist("auth_token"))
                .andExpect(cookie().doesNotExist("logged_in"))
                .andExpect(jsonPath("$.code").value("OK"))
                .andExpect(jsonPath("$.message").value("请求成功"))
                .andExpect(jsonPath("$.data.uuid").value("user-1"))
                .andExpect(jsonPath("$.data.nickname").value("tester"))
                .andExpect(jsonPath("$.data.email").value("tester@example.com"))
                .andExpect(jsonPath("$.data.avatarUrl").value("https://avatar/tester.png"));
    }

    @Test
    // 查询用户资料失败不代表会话失效，不能误删登录 Cookie。
    void meShouldKeepCookiesOnUserLookupFailure() throws Exception {
        when(sessionAuthService.getCurrentUser("token")).thenThrow(new BizException(ErrorCode.INTERNAL_ERROR));

        mockMvc.perform(get("/auth/me").cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isInternalServerError())
                .andExpect(cookie().doesNotExist("auth_token"))
                .andExpect(cookie().doesNotExist("logged_in"));
    }

    @Test
    // 未登录时仍应保持现有的 HTTP 200 契约。
    void meShouldReturnNotLoginResponseWithHttpOk() throws Exception {
        when(sessionAuthService.getCurrentUser("revoked")).thenThrow(new BizException(ErrorCode.NOT_LOGIN));

        mockMvc.perform(get("/auth/me").cookie(new Cookie("auth_token", "revoked")))
                .andExpect(status().isOk())
                .andExpect(cookie().doesNotExist("auth_token"))
                .andExpect(cookie().doesNotExist("logged_in"))
                .andExpect(jsonPath("$.code").value("NOT_LOGIN"))
                .andExpect(jsonPath("$.message").value("未登录或登录已过期"))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    // 登录标记不能代替认证凭证，前端收到 NOT_LOGIN 后自行删除标记。
    void meShouldReturnNotLoginWhenOnlyMarkerIsPresent() throws Exception {
        mockMvc.perform(get("/auth/me").cookie(new Cookie("logged_in", "1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("NOT_LOGIN"))
                .andExpect(cookie().doesNotExist("auth_token"))
                .andExpect(cookie().doesNotExist("logged_in"));
    }

    @Test
    // JWT 过期时保留 HTTP 200，通过业务码区分过期和未登录。
    void meShouldReturnTokenExpiredWithHttpOk() throws Exception {
        when(sessionAuthService.getCurrentUser("expired")).thenThrow(new BizException(ErrorCode.TOKEN_EXPIRED));

        mockMvc.perform(get("/auth/me").cookie(new Cookie("auth_token", "expired")))
                .andExpect(status().isOk())
                .andExpect(cookie().doesNotExist("auth_token"))
                .andExpect(cookie().doesNotExist("logged_in"))
                .andExpect(jsonPath("$.code").value("TOKEN_EXPIRED"))
                .andExpect(jsonPath("$.message").value("登录凭证已过期"))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    // 退出当前登录态时应调用 session 和 cookie 清理逻辑。
    void logoutShouldInvalidateCurrentTokenAndClearCookie() throws Exception {
        mockMvc.perform(post("/auth/logout").cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isOk())
                .andExpect(cookie().maxAge("auth_token", 0))
                .andExpect(cookie().maxAge("logged_in", 0))
                .andExpect(jsonPath("$.code").value("OK"))
                .andExpect(jsonPath("$.message").value("请求成功"));

        verify(sessionAuthService).logout("token");
    }

    @Test
    // 全部退出时应调用全量失效逻辑并清理 cookie。
    void logoutAllShouldInvalidateAllTokensAndClearCookie() throws Exception {
        mockMvc.perform(post("/auth/logout-all").cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isOk())
                .andExpect(cookie().maxAge("auth_token", 0))
                .andExpect(cookie().maxAge("logged_in", 0))
                .andExpect(jsonPath("$.code").value("OK"))
                .andExpect(jsonPath("$.message").value("请求成功"));

        verify(sessionAuthService).logoutAll("token");
    }
}
