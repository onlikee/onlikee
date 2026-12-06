package com.onlikee.module.application.service;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import com.onlikee.common.exception.*;
import com.onlikee.module.application.model.dto.ApplicationConnectVerifyDTO;
import com.onlikee.module.user.model.entity.UserEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationConnectVerificationServiceTest {
    @Mock StringRedisTemplate redis;
    @Mock ValueOperations<String, String> values;
    @Mock SiteOwnershipProbe probe;
    @InjectMocks ApplicationConnectVerificationService service;

    private final String url = "example.com/app";

    private UserEntity user() {
        UserEntity user = new UserEntity();
        user.setUuid("user1");
        user.setNickName("alice");
        return user;
    }

    private ApplicationConnectVerifyDTO request() {
        var request = new ApplicationConnectVerifyDTO();
        request.setAppUrl(url);
        return request;
    }

    @Test
    void bindsFiveMinuteGrantToAccountAndFullUrlAndConsumesOnce() {
        String verifiedUrl = "https://example.com/app";
        when(probe.verify(url, "alice")).thenReturn(verifiedUrl);
        when(redis.opsForValue()).thenReturn(values);
        var entries = new ConcurrentHashMap<String, String>();
        doAnswer(call -> entries.put(call.getArgument(0), call.getArgument(1))).when(values)
                .set(anyString(), anyString(), eq(Duration.ofMinutes(5)));
        when(values.getAndDelete(anyString())).thenAnswer(call -> entries.remove((String) call.getArgument(0)));
        long before = System.currentTimeMillis();
        long expiresAt = service.verify(user(), request());
        assertTrue(expiresAt >= before + 300_000 && expiresAt <= System.currentTimeMillis() + 300_000);
        assertThrows(BizException.class, () -> service.consume("user2", url));
        assertThrows(BizException.class, () -> service.consume("user1", url + "2"));
        assertEquals(verifiedUrl, service.consume("user1", url));
        assertEquals("请重新验证网站归属", assertThrows(BizException.class, () -> service.consume("user1", url)).getMessage());
    }

    @Test
    void failedProbeCannotWriteGrant() {
        when(probe.verify(url, "alice")).thenThrow(new BizException(ErrorCode.SITE_VERIFICATION_FAILED));
        assertThrows(BizException.class, () -> service.verify(user(), request()));
        verifyNoInteractions(redis);
    }
}
