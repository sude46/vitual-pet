package com.petdiary.mapper;

import com.petdiary.entity.UserItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserItemMapper {

    List<UserItem> findByUser(Long userId);

    UserItem findOne(@Param("userId") Long userId, @Param("itemId") Long itemId);

    int insert(UserItem userItem);

    int increase(@Param("userId") Long userId, @Param("itemId") Long itemId, @Param("delta") int delta);

    int addQuantity(@Param("userId") Long userId, @Param("itemId") Long itemId, @Param("delta") int delta);

    int decrease(@Param("userId") Long userId, @Param("itemId") Long itemId, @Param("delta") int delta);

    int deleteByItem(Long itemId);

    int deleteByUser(Long userId);
}
