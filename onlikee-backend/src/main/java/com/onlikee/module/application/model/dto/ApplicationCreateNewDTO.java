package com.onlikee.module.application.model.dto;

import java.util.Locale;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ApplicationCreateNewDTO {
    @NotBlank(message = "前端框架不能为空")
    private String framework;

    private MultipartFile appFile;

    @NotBlank(message = "应用名称不能为空")
    @Size(max = 100, message = "应用名称不能超过100个字符")
    private String appName;

    @NotBlank(message = "应用地址不能为空")
    private String appSubDomain;

    @NotBlank(message = "可见性不能为空")
    private String visibility;

    @NotBlank(message = "应用描述不能为空")
    @Size(max = 1000, message = "应用描述不能超过1000个字符")
    private String appDescription;

    @AssertTrue(message = "应用包不能为空")
    public boolean isAppFileValid() {
        return appFile != null && !appFile.isEmpty();
    }

    @AssertTrue(message = "应用地址格式无效")
    public boolean isAppSubDomainValid() {
        if (appSubDomain == null || appSubDomain.isBlank()) {
            return true;
        }
        return appSubDomain.length() <= 63
                && appSubDomain.matches("[a-z0-9](?:[a-z0-9-]*[a-z0-9])?");
    }

    public void setAppSubDomain(String appSubDomain) {
        this.appSubDomain = appSubDomain == null
                ? null
                : appSubDomain.trim().toLowerCase(Locale.ROOT);
    }
}
