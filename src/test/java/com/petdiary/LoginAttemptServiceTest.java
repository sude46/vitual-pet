package com.petdiary;

import com.petdiary.exception.BizException;
import com.petdiary.service.LoginAttemptService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginAttemptServiceTest {

    @Test
    @DisplayName("连续失败达到阈值后锁定，成功登录后解锁")
    void lockAfterFailuresAndResetOnSuccess() {
        LoginAttemptService service = new LoginAttemptService();
        String key = LoginAttemptService.key("Alice", "127.0.0.1");

        for (int i = 0; i < 5; i++) {
            service.onFailure(key);
        }
        BizException e = assertThrows(BizException.class, () -> service.checkAllowed(key));
        assertTrue(e.getMessage().contains("分钟后再试"));

        service.onSuccess(key);
        assertDoesNotThrow(() -> service.checkAllowed(key));
    }

    @Test
    @DisplayName("未达到阈值时仍可继续尝试")
    void allowBeforeThreshold() {
        LoginAttemptService service = new LoginAttemptService();
        String key = LoginAttemptService.key("bob", "127.0.0.1");

        service.onFailure(key);
        service.onFailure(key);
        service.onFailure(key);
        service.onFailure(key);
        assertDoesNotThrow(() -> service.checkAllowed(key));
    }
}
