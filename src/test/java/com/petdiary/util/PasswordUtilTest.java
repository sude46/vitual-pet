package com.petdiary.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {

    @Test
    @DisplayName("新密码使用 BCrypt 格式，同一密码两次结果不同")
    void encodeUsesBcrypt() {
        String first = PasswordUtil.encode("123456");
        String second = PasswordUtil.encode("123456");
        assertTrue(first.startsWith("$2"));
        assertEquals(60, first.length());
        assertNotEquals(first, second);
        assertFalse(PasswordUtil.needsUpgrade(first));
    }

    @Test
    @DisplayName("同一密码校验通过，错误密码校验失败")
    void matchesPassword() {
        String stored = PasswordUtil.encode("123456");
        assertTrue(PasswordUtil.matches("123456", stored));
        assertFalse(PasswordUtil.matches("1234567", stored));
        assertFalse(PasswordUtil.matches("", stored));
    }

    @Test
    @DisplayName("兼容旧的 盐$SHA-256 格式，并标记需要升级")
    void matchesLegacyHash() throws Exception {
        String salt = "00112233445566778899aabbccddeeff";
        String legacy = salt + "$" + sha256(salt, "123456");

        assertTrue(PasswordUtil.matches("123456", legacy));
        assertFalse(PasswordUtil.matches("000000", legacy));
        assertTrue(PasswordUtil.needsUpgrade(legacy));
    }

    @Test
    @DisplayName("非法存储格式与空值直接返回 false")
    void malformedStoredValue() {
        assertFalse(PasswordUtil.matches("123456", null));
        assertFalse(PasswordUtil.matches(null, "abc$def"));
        assertFalse(PasswordUtil.matches("123456", "noseparator"));
        assertFalse(PasswordUtil.matches("123456", "$abc"));
        assertFalse(PasswordUtil.matches("123456", "abc$"));
        assertFalse(PasswordUtil.matches("123456", "$2a$bad"));
    }

    private String sha256(String salt, String raw) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] result = digest.digest((salt + raw).getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(result);
    }
}
