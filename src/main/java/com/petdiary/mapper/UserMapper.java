package com.petdiary.mapper;

import com.petdiary.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserMapper {

    User findByUsername(String username);

    User findById(Long id);

    int insert(User user);

    int updateProfile(@Param("id") Long id, @Param("nickname") String nickname);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(Long id);

    List<User> findPage(@Param("offset") int offset, @Param("limit") int limit);

    long count();

    long countNormal();
}
