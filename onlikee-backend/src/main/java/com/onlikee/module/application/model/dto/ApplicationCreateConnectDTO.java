package com.onlikee.module.application.model.dto;

import com.onlikee.common.util.UrlUtils;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ApplicationCreateConnectDTO {
    @NotBlank(message = "应用名称不能为空")
    @Size(max = 100, message = "应用名称不能超过100个字符")
    private String appName;

    @NotBlank(message = "网站地址不能为空")
    private String appUrl;

    @NotBlank(message = "可见性不能为空")
    private String visibility;

    @NotBlank(message = "应用描述不能为空")
    @Size(max = 1000, message = "应用描述不能超过1000个字符")
    private String appDescription;

    @AssertTrue(message = "网站地址格式无效")
    public boolean isAppUrlValid() {
        if (appUrl == null || appUrl.isBlank()) {
            return true;
        }
        return UrlUtils.isUrl(appUrl);
    }
}
