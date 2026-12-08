package com.petdiary.service;

import com.petdiary.entity.Item;

import java.util.List;

public interface ShopService {

    List<Item> shopItems();

    void buy(Long userId, Long itemId);
}
