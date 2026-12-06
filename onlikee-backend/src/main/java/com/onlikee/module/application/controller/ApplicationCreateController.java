package com.onlikee.module.application.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.onlikee.module.application.model.dto.ApplicationConnectVerifyDTO;
import com.onlikee.module.application.model.vo.ApplicationConnectVerifyVO;
import com.onlikee.module.application.model.dto.ApplicationCreateCollectDTO;
import com.onlikee.module.application.model.dto.ApplicationCreateConnectDTO;
import com.onlikee.module.application.model.dto.ApplicationCreateNewDTO;
import com.onlikee.module.application.model.vo.ApplicationCreateCollectVO;
import com.onlikee.module.application.model.vo.ApplicationCreateConnectVO;
import com.onlikee.module.application.model.vo.ApplicationCreateNewVO;
import com.onlikee.common.response.ApiResponse;
import com.onlikee.module.user.model.entity.UserEntity;
import com.onlikee.module.auth.service.SessionAuthService;
import com.onlikee.module.application.service.ApplicationCreateService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/application/create")
public class ApplicationCreateController {
    @Autowired
    private ApplicationCreateService applicationCreateService;

    @Autowired
    private SessionAuthService sessionAuthService;

    //consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    //非 multipart/form-data 的请求会在映射阶段就被挡住，通常返回 415 Unsupported Media Type
    @PostMapping(value = "/new", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<ApplicationCreateNewVO> applicationCreateNew(
            @CookieValue(value = "auth_token", required = false) String token,
            @Valid @ModelAttribute ApplicationCreateNewDTO applicationCreateNewDTO) {
        UserEntity user = sessionAuthService.getCurrentUser(token);
        ApplicationCreateNewVO applicationCreateNewVO = applicationCreateService.applicationCreateNew(user, applicationCreateNewDTO);
        return ApiResponse.success("应用创建成功！", applicationCreateNewVO);
    }

    @PostMapping("/connect/verify")
    public ApiResponse<ApplicationConnectVerifyVO> applicationCreateConnectVerify(
            @CookieValue(value = "auth_token", required = false) String token,
            @Valid @RequestBody ApplicationConnectVerifyDTO applicationConnectVerifyDTO) {
        UserEntity user = sessionAuthService.getCurrentUser(token);
        ApplicationConnectVerifyVO applicationConnectVerifyVO = applicationCreateService.applicationCreateConnectVerify(user, applicationConnectVerifyDTO);
        return ApiResponse.success("验证成功", applicationConnectVerifyVO);
    }

    @PostMapping("/connect")
    public ApiResponse<ApplicationCreateConnectVO> applicationCreateConnect(
            @CookieValue(value = "auth_token", required = false) String token,
            @Valid @RequestBody ApplicationCreateConnectDTO applicationCreateConnectDTO) {
        UserEntity user = sessionAuthService.getCurrentUser(token);
        ApplicationCreateConnectVO applicationCreateConnectVO = applicationCreateService.applicationCreateConnect(user, applicationCreateConnectDTO);
        return ApiResponse.success("应用创建成功！", applicationCreateConnectVO);
    }

    @PostMapping("/collect")
    public ApiResponse<ApplicationCreateCollectVO> applicationCreateCollect(
            @CookieValue(value = "auth_token", required = false) String token,
            @Valid @RequestBody ApplicationCreateCollectDTO applicationCreateCollectDTO) {
        UserEntity user = sessionAuthService.getCurrentUser(token);
        ApplicationCreateCollectVO applicationCreateCollectVO = applicationCreateService.applicationCreateCollect(user, applicationCreateCollectDTO);
        return ApiResponse.success("应用收录成功！", applicationCreateCollectVO);
    }
}
