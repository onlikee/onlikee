package com.onlikee.module.application.service;

import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.onlikee.common.exception.BizException;
import com.onlikee.common.exception.ErrorCode;
import com.onlikee.module.application.model.dto.ApplicationConnectVerifyDTO;
import com.onlikee.module.user.model.entity.UserEntity;

@Service
public class ApplicationConnectVerificationService {
    private static final Duration TTL = Duration.ofMinutes(5);
    private final StringRedisTemplate redis;
    private final SiteOwnershipProbe probe;

    public ApplicationConnectVerificationService(StringRedisTemplate redis, SiteOwnershipProbe probe) {
        this.redis = redis;
        this.probe = probe;
    }

    public long verify(UserEntity user, ApplicationConnectVerifyDTO request) {
        String verifiedUrl = probe.verify(request.getAppUrl(), user.getNickName());
        long expiresAt = System.currentTimeMillis() + TTL.toMillis();
        redis.opsForValue().set(key(user.getUuid(), request.getAppUrl()), verifiedUrl, TTL);
        return expiresAt;
    }

    public String consume(String uuid, String appUrl) {
        String verifiedUrl = redis.opsForValue().getAndDelete(key(uuid, appUrl));
        if (verifiedUrl == null) {
            throw new BizException(ErrorCode.SITE_VERIFICATION_REQUIRED);
        }
        return verifiedUrl;
    }

    private String key(String uuid, String appUrl) {
        return "application:connect:verified:" + uuid + ":" + appUrl;
    }
}
