package com.petdiary.service.impl;

import com.petdiary.constant.CoinReason;
import com.petdiary.entity.Item;
import com.petdiary.exception.BizException;
import com.petdiary.mapper.ItemMapper;
import com.petdiary.mapper.UserItemMapper;
import com.petdiary.service.CoinService;
import com.petdiary.service.ShopService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ShopServiceImpl implements ShopService {

    private final ItemMapper itemMapper;
    private final UserItemMapper userItemMapper;
    private final CoinService coinService;

    public ShopServiceImpl(ItemMapper itemMapper, UserItemMapper userItemMapper, CoinService coinService) {
        this.itemMapper = itemMapper;
        this.userItemMapper = userItemMapper;
        this.coinService = coinService;
    }

    @Override
    public List<Item> shopItems() {
        return itemMapper.findOnShelf();
    }

    @Override
    @Transactional
    public void buy(Long userId, Long itemId) {
        Item item = itemMapper.findById(itemId);
        if (item == null || item.getOnShelf() == null || item.getOnShelf() != 1) {
            throw new BizException("该道具已下架");
        }
        int price = item.getPrice() == null || item.getPrice() < 1 ? 30 : item.getPrice();
        coinService.spend(userId, price, CoinReason.PURCHASE, "ITEM", itemId);
        userItemMapper.addQuantity(userId, itemId, 1);
    }
}
