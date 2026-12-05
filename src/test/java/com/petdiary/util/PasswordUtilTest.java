package com.petdiary.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {

    @Test
    @DisplayName("加密结果格式为 32 位盐 + $ + 64 位哈希")
    void encodeFormat() {
        String stored = PasswordUtil.encode("123456");
        String[] parts = stored.split("\\$");
        assertEquals(2, parts.length);
        assertEquals(32, parts[0].length());
        assertEquals(64, parts[1].length());
        assertTrue(parts[0].matches("[0-9a-f]+"));
        assertTrue(parts[1].matches("[0-9a-f]+"));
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
    @DisplayName("每次加密使用随机盐，结果不同但都能校验")
    void randomSalt() {
        String first = PasswordUtil.encode("123456");
        String second = PasswordUtil.encode("123456");
        assertNotEquals(first, second);
        assertTrue(PasswordUtil.matches("123456", first));
        assertTrue(PasswordUtil.matches("123456", second));
    }

    @Test
    @DisplayName("非法存储格式与空值直接返回 false")
    void malformedStoredValue() {
        assertFalse(PasswordUtil.matches("123456", null));
        assertFalse(PasswordUtil.matches(null, "abc$def"));
        assertFalse(PasswordUtil.matches("123456", "noseparator"));
        assertFalse(PasswordUtil.matches("123456", "$abc"));
        assertFalse(PasswordUtil.matches("123456", "abc$"));
    }
}
