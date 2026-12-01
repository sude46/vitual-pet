package com.petdiary.service;

import com.petdiary.entity.Item;
import com.petdiary.entity.UserItem;

import java.util.List;

public interface ItemService {

    List<Item> listOnShelf();

    List<Item> listAll();

    Item get(Long id);

    void save(Item item);

    void update(Item item);

    void toggle(Long id);

    void delete(Long id);

    List<UserItem> userItems(Long userId);
}
