package com.onlikee.module.auth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.onlikee.module.user.converter.ToVO;
import com.onlikee.module.user.model.vo.UserInfoVO;
import com.onlikee.common.response.ApiResponse;
import com.onlikee.module.user.model.entity.UserEntity;
import com.onlikee.module.auth.service.AuthCookieService;
import com.onlikee.module.auth.service.SessionAuthService;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/auth")
public class UserController {

    @Autowired
    private SessionAuthService sessionAuthService;
    @Autowired
    private AuthCookieService authCookieService;

    @GetMapping("/me")
    public ApiResponse<UserInfoVO> me(@CookieValue("auth_token") String token) {
        UserEntity user = sessionAuthService.getCurrentUser(token);
        return ApiResponse.success(ToVO.toUserInfoVO(user));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(
            @CookieValue("auth_token") String token,
            HttpServletResponse response) {
        sessionAuthService.logout(token);
        authCookieService.clearToken(response);
        return ApiResponse.success(null);
    }

    @PostMapping("/logout-all")
    public ApiResponse<Void> logoutAll(
            @CookieValue("auth_token") String token,
            HttpServletResponse response) {
        sessionAuthService.logoutAll(token);
        authCookieService.clearToken(response);
        return ApiResponse.success(null);
    }
}
