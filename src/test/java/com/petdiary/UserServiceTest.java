package com.petdiary;

import com.petdiary.entity.User;
import com.petdiary.entity.UserItem;
import com.petdiary.mapper.UserItemMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserServiceTest extends BaseServiceTest {

    @Autowired
    private UserItemMapper userItemMapper;

    @Test
    @DisplayName("注册成功后可登录，密码以加盐哈希保存")
    void registerAndLogin() {
        String username = uniqueName();
        userService.register(username, "123456", "小明");

        User user = userService.login(username, "123456");
        assertNotNull(user.getId());
        assertEquals("小明", user.getNickname());
        assertEquals("USER", user.getRole());
        assertEquals(1, user.getStatus());
        assertNotEquals("123456", user.getPassword());
        assertTrue(user.getPassword().contains("$"));
    }

    @Test
    @DisplayName("密码错误时登录失败")
    void loginWithWrongPassword() {
        User user = newUser();
        assertBiz(() -> userService.login(user.getUsername(), "000000"), "用户名或密码错误");
    }

    @Test
    @DisplayName("用户名重复时注册失败")
    void registerDuplicateUsername() {
        User user = newUser();
        assertBiz(() -> userService.register(user.getUsername(), "123456", "重复"), "用户名已被占用");
    }

    @Test
    @DisplayName("用户名长度与字符不合法时注册失败")
    void registerInvalidUsername() {
        assertBiz(() -> userService.register("ab", "123456", "短名"), "用户名需为 3-20 位");
    }

    @Test
    @DisplayName("密码少于 6 位时注册失败")
    void registerShortPassword() {
        assertBiz(() -> userService.register(uniqueName(), "123", "短密码"), "密码不能少于 6 位");
    }

    @Test
    @DisplayName("密码过长时注册失败")
    void registerTooLongPassword() {
        assertBiz(() -> userService.register(uniqueName(), "a".repeat(65), "长密码"), "密码过长");
    }

    @Test
    @DisplayName("账号被禁用后不能登录")
    void disabledUserCannotLogin() {
        User user = newUser();
        userService.toggleStatus(user.getId());
        assertBiz(() -> userService.login(user.getUsername(), "123456"), "该账号已被禁用");
    }

    @Test
    @DisplayName("修改密码后旧密码失效、新密码可登录")
    void changePassword() {
        User user = newUser();
        userService.changePassword(user.getId(), "123456", "654321");
        assertBiz(() -> userService.login(user.getUsername(), "123456"), "用户名或密码错误");
        assertNotNull(userService.login(user.getUsername(), "654321"));
    }

    @Test
    @DisplayName("原密码不正确时不能修改密码")
    void changePasswordWithWrongOld() {
        User user = newUser();
        assertBiz(() -> userService.changePassword(user.getId(), "000000", "654321"), "原密码不正确");
    }

    @Test
    @DisplayName("注册即赠送两种基础道具")
    void registerGrantsStarterItems() {
        User user = newUser();
        List<UserItem> items = userItemMapper.findByUser(user.getId());
        assertFalse(items.isEmpty());
        assertEquals(2, items.size());
        items.forEach(item -> assertEquals(3, item.getQuantity()));
    }
}
