package com.petdiary;

import com.petdiary.entity.User;
import com.petdiary.mapper.UserMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUpgradeTest extends BaseServiceTest {

    @Autowired
    private UserMapper userMapper;

    @Test
    @DisplayName("旧 SHA-256 密码登录成功后自动升级为 BCrypt")
    void upgradeLegacyHashOnLogin() throws Exception {
        User user = newUser();
        String salt = "00112233445566778899aabbccddeeff";
        userMapper.updatePassword(user.getId(), salt + "$" + sha256(salt, "123456"));

        userService.login(user.getUsername(), "123456");

        String stored = userMapper.findById(user.getId()).getPassword();
        assertTrue(stored.startsWith("$2"), "登录后应保存为 BCrypt 格式");
    }

    private String sha256(String salt, String raw) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] result = digest.digest((salt + raw).getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(result);
    }
}
