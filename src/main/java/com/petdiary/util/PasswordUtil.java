package com.petdiary.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * 密码工具：
 * 1. 新密码使用 BCrypt（自带随机盐、可调强度）；
 * 2. 兼容旧格式 "盐hex$SHA-256哈希hex"，老账号登录成功后自动升级。
 */
public final class PasswordUtil {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder(10);
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final HexFormat HEX = HexFormat.of();

    private PasswordUtil() {
    }

    public static String encode(String rawPassword) {
        return ENCODER.encode(rawPassword);
    }

    public static boolean matches(String rawPassword, String stored) {
        if (rawPassword == null || stored == null) {
            return false;
        }
        if (isBcrypt(stored)) {
            try {
                return ENCODER.matches(rawPassword, stored);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        return matchesLegacy(rawPassword, stored);
    }

    /**
     * 旧哈希需要在校验成功后重新用 BCrypt 保存。
     */
    public static boolean needsUpgrade(String stored) {
        return stored != null && !isBcrypt(stored);
    }

    private static boolean isBcrypt(String stored) {
        return stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$");
    }

    private static boolean matchesLegacy(String rawPassword, String stored) {
        int index = stored.indexOf('$');
        if (index <= 0 || index == stored.length() - 1) {
            return false;
        }
        String salt = stored.substring(0, index);
        String expected = stored.substring(index + 1);
        String actual = sha256(salt, rawPassword);
        return MessageDigest.isEqual(
                actual.getBytes(StandardCharsets.UTF_8),
                expected.getBytes(StandardCharsets.UTF_8));
    }

    private static String sha256(String salt, String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] result = digest.digest((salt + rawPassword).getBytes(StandardCharsets.UTF_8));
            return HEX.formatHex(result);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前 JDK 不支持 SHA-256", e);
        }
    }
}
