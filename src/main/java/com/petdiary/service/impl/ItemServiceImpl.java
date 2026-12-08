package com.petdiary.service.impl;

import com.petdiary.entity.Item;
import com.petdiary.entity.UserItem;
import com.petdiary.exception.BizException;
import com.petdiary.mapper.ItemMapper;
import com.petdiary.mapper.UserItemMapper;
import com.petdiary.service.ItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ItemServiceImpl implements ItemService {

    private final ItemMapper itemMapper;
    private final UserItemMapper userItemMapper;

    public ItemServiceImpl(ItemMapper itemMapper, UserItemMapper userItemMapper) {
        this.itemMapper = itemMapper;
        this.userItemMapper = userItemMapper;
    }

    @Override
    public List<Item> listOnShelf() {
        return itemMapper.findOnShelf();
    }

    @Override
    public List<Item> listAll() {
        return itemMapper.findAll();
    }

    @Override
    public Item get(Long id) {
        return itemMapper.findById(id);
    }

    @Override
    public void save(Item item) {
        validate(item);
        item.setOnShelf(1);
        if (item.getImagePath() == null) {
            item.setImagePath("");
        }
        itemMapper.insert(item);
    }

    @Override
    public void update(Item item) {
        validate(item);
        if (itemMapper.findById(item.getId()) == null) {
            throw new BizException("道具不存在");
        }
        itemMapper.update(item);
    }

    private void validate(Item item) {
        if (item.getName() == null || item.getName().isBlank()) {
            throw new BizException("道具名称不能为空");
        }
        checkDelta(item.getHungerDelta());
        checkDelta(item.getMoodDelta());
        checkDelta(item.getHealthDelta());
        if (item.getPrice() == null) {
            item.setPrice(30);
        }
        if (item.getPrice() < 1 || item.getPrice() > 9999) {
            throw new BizException("道具价格需在 1 到 9999 金币之间");
        }
    }

    private void checkDelta(Integer value) {
        if (value == null || value < -100 || value > 100) {
            throw new BizException("道具属性变化值需在 -100 到 100 之间");
        }
    }

    @Override
    public void toggle(Long id) {
        Item item = itemMapper.findById(id);
        if (item == null) {
            throw new BizException("道具不存在");
        }
        itemMapper.updateOnShelf(id, item.getOnShelf() != null && item.getOnShelf() == 1 ? 0 : 1);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        userItemMapper.deleteByItem(id);
        itemMapper.deleteById(id);
    }

    @Override
    public List<UserItem> userItems(Long userId) {
        return userItemMapper.findByUser(userId);
    }
}
