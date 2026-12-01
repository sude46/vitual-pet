package com.petdiary.mapper;

import com.petdiary.entity.Item;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ItemMapper {

    List<Item> findOnShelf();

    List<Item> findAll();

    Item findById(Long id);

    int insert(Item item);

    int update(Item item);

    int updateOnShelf(@Param("id") Long id, @Param("onShelf") Integer onShelf);

    int deleteById(Long id);

    long count();
}
