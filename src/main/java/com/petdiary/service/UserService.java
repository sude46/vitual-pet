package com.petdiary.service;

import com.petdiary.entity.User;
import com.petdiary.util.PageResult;

public interface UserService {

    User login(String username, String rawPassword);

    User get(Long id);

    void register(String username, String rawPassword, String nickname);

    void updateProfile(Long userId, String nickname);

    void changePassword(Long userId, String oldPassword, String newPassword);

    PageResult<User> page(int page, int size);

    void toggleStatus(Long id);

    void delete(Long id, Long operatorId);

    long count();
}
