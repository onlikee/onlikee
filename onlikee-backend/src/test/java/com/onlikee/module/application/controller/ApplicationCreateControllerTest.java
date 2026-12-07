package com.onlikee.module.application.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.onlikee.common.exception.BizException;
import com.onlikee.common.exception.ErrorCode;
import com.onlikee.common.exception.GlobalExceptionHandler;
import com.onlikee.module.application.model.dto.ApplicationCreateCollectDTO;
import com.onlikee.module.application.model.dto.ApplicationCreateConnectDTO;
import com.onlikee.module.application.model.dto.ApplicationCreateNewDTO;
import com.onlikee.module.application.model.vo.ApplicationCreateCollectVO;
import com.onlikee.module.application.model.vo.ApplicationCreateConnectVO;
import com.onlikee.module.application.model.vo.ApplicationCreateNewVO;
import com.onlikee.module.user.model.entity.UserEntity;
import com.onlikee.module.auth.service.SessionAuthService;
import com.onlikee.module.application.service.ApplicationCreateService;
import com.onlikee.module.application.model.dto.ApplicationConnectVerifyDTO;
import com.onlikee.module.application.model.vo.ApplicationConnectVerifyVO;

import jakarta.servlet.http.Cookie;

@WebMvcTest(ApplicationCreateController.class)
@Import(GlobalExceptionHandler.class)
class ApplicationCreateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApplicationCreateService applicationCreateService;

    @MockitoBean
    private SessionAuthService sessionAuthService;

    @MockitoBean
    private CacheManager cacheManager;

    @Test
    void verificationReturnsExpiryForAuthenticatedUser() throws Exception {
        UserEntity user = new UserEntity();
        when(sessionAuthService.getCurrentUser("token")).thenReturn(user);
        ApplicationConnectVerifyVO result = new ApplicationConnectVerifyVO();
        result.setExpiresAt(123456789L);
        when(applicationCreateService.applicationCreateConnectVerify(eq(user), any(ApplicationConnectVerifyDTO.class)))
                .thenReturn(result);

        mockMvc.perform(post("/application/create/connect/verify")
                        .cookie(new Cookie("auth_token", "token"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"appUrl":"https://example.com/app"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("OK"))
                .andExpect(jsonPath("$.data.expiresAt").value(123456789L));
    }

    @Test
    // multipart 参数完整时应成功创建应用并返回 URL。
    void applicationCreateNewShouldReturnSuccessResponse() throws Exception {
        UserEntity user = new UserEntity();
        user.setUuid("user-1");
        ApplicationCreateNewVO vo = new ApplicationCreateNewVO();
        vo.setAppUrl("https://demo.onlikee.com/");
        when(sessionAuthService.getCurrentUser("token")).thenReturn(user);
        when(applicationCreateService.applicationCreateNew(eq(user), any(ApplicationCreateNewDTO.class))).thenReturn(vo);

        mockMvc.perform(multipart("/application/create/new")
                        .file(new MockMultipartFile(
                                "appFile", "dist.zip", "application/zip", "zip-content".getBytes()))
                        .param("framework", "html")
                        .param("appName", "Demo")
                        .param("appSubDomain", " Demo ")
                        .param("visibility", "public")
                        .param("appDescription", "description")
                        .cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("OK"))
                .andExpect(jsonPath("$.message").value("应用创建成功！"))
                .andExpect(jsonPath("$.data.appUrl").value("https://demo.onlikee.com/"));

        ArgumentCaptor<ApplicationCreateNewDTO> dtoCaptor = ArgumentCaptor.forClass(ApplicationCreateNewDTO.class);
        verify(applicationCreateService).applicationCreateNew(eq(user), dtoCaptor.capture());
        verify(sessionAuthService).getCurrentUser("token");
        ApplicationCreateNewDTO capturedDTO = dtoCaptor.getValue();
        assertEquals("html", capturedDTO.getFramework());
        assertEquals("dist.zip", capturedDTO.getAppFile().getOriginalFilename());
        assertEquals("Demo", capturedDTO.getAppName());
        assertEquals("demo", capturedDTO.getAppSubDomain());
    }

    @Test
    void applicationCreateNewShouldRejectMissingAuthCookieBeforeCallingServices() throws Exception {
        mockMvc.perform(multipart("/application/create/new")
                        .file(new MockMultipartFile(
                                "appFile", "dist.zip", "application/zip", "zip-content".getBytes()))
                        .param("framework", "html")
                        .param("appName", "Demo")
                        .param("appSubDomain", "demo")
                        .param("visibility", "public")
                        .param("appDescription", "description"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("NOT_LOGIN"))
                .andExpect(jsonPath("$.message").value("未登录或登录已过期"));

        verifyNoInteractions(sessionAuthService, applicationCreateService);
    }

    @Test
    // 旧的单 HTML 上传应按统一 ZIP 合同返回应用包无效。
    void applicationCreateNewShouldRejectSingleHtmlUpload() throws Exception {
        UserEntity user = new UserEntity();
        user.setUuid("user-1");
        when(sessionAuthService.getCurrentUser("token")).thenReturn(user);
        when(applicationCreateService.applicationCreateNew(eq(user), any(ApplicationCreateNewDTO.class)))
                .thenThrow(new BizException(ErrorCode.APPLICATION_PACKAGE_INVALID, "应用包必须是 zip 压缩包"));

        mockMvc.perform(multipart("/application/create/new")
                        .file(new MockMultipartFile(
                                "appFile", "index.html", "text/html", "<html></html>".getBytes()))
                        .param("framework", "html")
                        .param("appName", "Demo")
                        .param("appSubDomain", "demo")
                        .param("visibility", "public")
                        .param("appDescription", "description")
                        .cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("APPLICATION_PACKAGE_INVALID"))
                .andExpect(jsonPath("$.message").value("应用包必须是 zip 压缩包"));
    }

    @Test
    // JSON 参数完整时应成功接入已有网站并返回应用 URL。
    void applicationCreateConnectShouldReturnSuccessResponse() throws Exception {
        UserEntity user = new UserEntity();
        user.setUuid("user-1");
        ApplicationCreateConnectVO vo = new ApplicationCreateConnectVO();
        vo.setAppUrl("https://www.demo.com");
        when(sessionAuthService.getCurrentUser("token")).thenReturn(user);
        when(applicationCreateService.applicationCreateConnect(eq(user), any(ApplicationCreateConnectDTO.class))).thenReturn(vo);

        mockMvc.perform(post("/application/create/connect")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "appName": "Demo",
                                  "appUrl": "https://www.demo.com",
                                  "visibility": "public",
                                  "appDescription": "description"
                                }
                                """)
                        .cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("OK"))
                .andExpect(jsonPath("$.message").value("应用创建成功！"))
                .andExpect(jsonPath("$.data.appUrl").value("https://www.demo.com"));

        ArgumentCaptor<ApplicationCreateConnectDTO> dtoCaptor = ArgumentCaptor.forClass(ApplicationCreateConnectDTO.class);
        verify(applicationCreateService).applicationCreateConnect(eq(user), dtoCaptor.capture());
        verify(sessionAuthService).getCurrentUser("token");
        ApplicationCreateConnectDTO capturedDTO = dtoCaptor.getValue();
        assertEquals("Demo", capturedDTO.getAppName());
        assertEquals("https://www.demo.com", capturedDTO.getAppUrl());
    }

    @Test
    // JSON 参数完整时应成功收录网站并返回应用 URL。
    void applicationCreateCollectShouldReturnSuccessResponse() throws Exception {
        UserEntity user = new UserEntity();
        user.setUuid("user-1");
        ApplicationCreateCollectVO vo = new ApplicationCreateCollectVO();
        vo.setAppUrl("https://www.demo.com");
        when(sessionAuthService.getCurrentUser("token")).thenReturn(user);
        when(applicationCreateService.applicationCreateCollect(eq(user), any(ApplicationCreateCollectDTO.class))).thenReturn(vo);

        mockMvc.perform(post("/application/create/collect")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "appName": "Demo",
                                  "appUrl": "https://www.demo.com",
                                  "visibility": "public",
                                  "appDescription": "description"
                                }
                                """)
                        .cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("OK"))
                .andExpect(jsonPath("$.message").value("应用收录成功！"))
                .andExpect(jsonPath("$.data.appUrl").value("https://www.demo.com"));

        ArgumentCaptor<ApplicationCreateCollectDTO> dtoCaptor = ArgumentCaptor.forClass(ApplicationCreateCollectDTO.class);
        verify(applicationCreateService).applicationCreateCollect(eq(user), dtoCaptor.capture());
        verify(sessionAuthService).getCurrentUser("token");
        ApplicationCreateCollectDTO capturedDTO = dtoCaptor.getValue();
        assertEquals("Demo", capturedDTO.getAppName());
        assertEquals("https://www.demo.com", capturedDTO.getAppUrl());
    }

    @Test
    // 缺少上传文件时应触发参数校验失败。
    void applicationCreateNewShouldReturnValidationFailedWhenAppFileIsMissing() throws Exception {
        mockMvc.perform(multipart("/application/create/new")
                        .param("framework", "html")
                        .param("appName", "Demo")
                        .param("appSubDomain", "demo")
                        .param("visibility", "public")
                        .param("appDescription", "description")
                        .cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").value("appFile不能为空"));

        verify(sessionAuthService, never()).getCurrentUser(any());
        verify(applicationCreateService, never()).applicationCreateNew(any(), any());
    }

    @Test
    // 缺少必填文本字段时应触发参数校验失败。
    void applicationCreateNewShouldReturnValidationFailedWhenAppSubDomainIsMissing() throws Exception {
        mockMvc.perform(multipart("/application/create/new")
                        .file(new MockMultipartFile(
                                "appFile", "dist.zip", "application/zip", "zip-content".getBytes()))
                        .param("framework", "html")
                        .param("appName", "Demo")
                        .param("visibility", "public")
                        .param("appDescription", "description")
                        .cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").value("appSubDomain不能为空"));

        verify(sessionAuthService, never()).getCurrentUser(any());
        verify(applicationCreateService, never()).applicationCreateNew(any(), any());
    }

    @Test
    // 自建应用只允许单标签 DNS 子域名。
    void applicationCreateNewShouldReturnValidationFailedWhenAppSubDomainIsInvalid() throws Exception {
        mockMvc.perform(multipart("/application/create/new")
                        .file(new MockMultipartFile(
                                "appFile", "dist.zip", "application/zip", "zip-content".getBytes()))
                        .param("framework", "html")
                        .param("appName", "Demo")
                        .param("appSubDomain", "nested.demo")
                        .param("visibility", "public")
                        .param("appDescription", "description")
                        .cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").value("appSubDomain格式无效"));

        verify(sessionAuthService, never()).getCurrentUser(any());
        verify(applicationCreateService, never()).applicationCreateNew(any(), any());
    }

    @Test
    // 子域名的单个 DNS 标签不能超过 63 个字符。
    void applicationCreateNewShouldReturnValidationFailedWhenAppSubDomainIsTooLong() throws Exception {
        mockMvc.perform(multipart("/application/create/new")
                        .file(new MockMultipartFile(
                                "appFile", "dist.zip", "application/zip", "zip-content".getBytes()))
                        .param("framework", "html")
                        .param("appName", "Demo")
                        .param("appSubDomain", "a".repeat(64))
                        .param("visibility", "public")
                        .param("appDescription", "description")
                        .cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").value("appSubDomain格式无效"));

        verify(sessionAuthService, never()).getCurrentUser(any());
        verify(applicationCreateService, never()).applicationCreateNew(any(), any());
    }

    @Test
    // Connect 缺少必填字段时应在进入登录态解析前触发参数校验失败。
    void applicationCreateConnectShouldReturnValidationFailedWhenRequiredFieldIsMissing() throws Exception {
        mockMvc.perform(post("/application/create/connect")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "appName": "Demo",
                                  "visibility": "public",
                                  "appDescription": "description"
                                }
                                """)
                        .cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").value("appUrl不能为空"));

        verify(sessionAuthService, never()).getCurrentUser(any());
        verify(applicationCreateService, never()).applicationCreateConnect(any(), any());
    }

    @Test
    // Connect 的 appUrl 必须是 HTTP(S) URL 或裸域名，非法值应在登录态解析前被拦截。
    void applicationCreateConnectShouldReturnValidationFailedWhenAppUrlIsInvalid() throws Exception {
        mockMvc.perform(post("/application/create/connect")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "appName": "Demo",
                                  "appUrl": "demo",
                                  "visibility": "public",
                                  "appDescription": "description"
                                }
                                """)
                        .cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").value("appUrl格式无效"));

        verify(sessionAuthService, never()).getCurrentUser(any());
        verify(applicationCreateService, never()).applicationCreateConnect(any(), any());
    }

    @Test
    // Collect 缺少必填字段时应在进入登录态解析前触发参数校验失败。
    void applicationCreateCollectShouldReturnValidationFailedWhenRequiredFieldIsMissing() throws Exception {
        mockMvc.perform(post("/application/create/collect")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "appName": "Demo",
                                  "visibility": "public",
                                  "appDescription": "description"
                                }
                                """)
                        .cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").value("appUrl不能为空"));

        verify(sessionAuthService, never()).getCurrentUser(any());
        verify(applicationCreateService, never()).applicationCreateCollect(any(), any());
    }

    @Test
    // Collect 的 appUrl 必须是 HTTP(S) URL 或裸域名，非法值应在登录态解析前被拦截。
    void applicationCreateCollectShouldReturnValidationFailedWhenAppUrlIsInvalid() throws Exception {
        mockMvc.perform(post("/application/create/collect")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "appName": "Demo",
                                  "appUrl": "demo",
                                  "visibility": "public",
                                  "appDescription": "description"
                                }
                                """)
                        .cookie(new Cookie("auth_token", "token")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").value("appUrl格式无效"));

        verify(sessionAuthService, never()).getCurrentUser(any());
        verify(applicationCreateService, never()).applicationCreateCollect(any(), any());
    }
}
