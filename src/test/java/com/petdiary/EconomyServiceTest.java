package com.petdiary;

import com.petdiary.entity.CoinLog;
import com.petdiary.entity.Item;
import com.petdiary.entity.Pet;
import com.petdiary.entity.User;
import com.petdiary.entity.UserItem;
import com.petdiary.mapper.UserItemMapper;
import com.petdiary.mapper.UserMapper;
import com.petdiary.service.CheckinService;
import com.petdiary.service.CoinService;
import com.petdiary.service.ItemService;
import com.petdiary.service.ShopService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EconomyServiceTest extends BaseServiceTest {

    @Autowired
    private ShopService shopService;
    @Autowired
    private CheckinService checkinService;
    @Autowired
    private CoinService coinService;
    @Autowired
    private ItemService itemService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private UserItemMapper userItemMapper;

    private int priceOf(Item item) {
        return item.getPrice() == null ? 30 : item.getPrice();
    }

    private Item cheapestItem() {
        List<Item> items = itemService.listOnShelf();
        assertFalse(items.isEmpty(), "演示数据中应有上架道具");
        return items.stream().min((a, b) -> Integer.compare(priceOf(a), priceOf(b))).orElseThrow();
    }

    @Test
    @DisplayName("新用户默认 50 金币，签到获得 10 金币且当天不能重复签到")
    void checkinRewardsOncePerDay() {
        User user = newUser();
        assertEquals(50, coinService.balance(user.getId()));
        assertFalse(checkinService.checkedInToday(user.getId()));

        assertEquals(10, checkinService.checkIn(user.getId()));
        assertEquals(60, coinService.balance(user.getId()));
        assertTrue(checkinService.checkedInToday(user.getId()));

        assertBiz(() -> checkinService.checkIn(user.getId()), "已经签到");
        assertEquals(60, coinService.balance(user.getId()));

        List<CoinLog> logs = coinService.logs(user.getId(), 10);
        assertEquals("CHECKIN", logs.get(0).getReason());
        assertEquals(10, logs.get(0).getDelta());
        assertEquals(60, logs.get(0).getBalanceAfter());
    }

    @Test
    @DisplayName("购买道具扣除金币并累加背包数量")
    void buyItemSpendsCoinsAndStacksInventory() {
        User user = newUser();
        Item item = cheapestItem();

        shopService.buy(user.getId(), item.getId());
        assertEquals(50 - priceOf(item), coinService.balance(user.getId()));
        UserItem owned = userItemMapper.findOne(user.getId(), item.getId());
        assertNotNull(owned);
        assertEquals(1, owned.getQuantity());

        shopService.buy(user.getId(), item.getId());
        assertEquals(50 - priceOf(item) * 2, coinService.balance(user.getId()));
        assertEquals(2, userItemMapper.findOne(user.getId(), item.getId()).getQuantity());

        List<CoinLog> logs = coinService.logs(user.getId(), 10);
        assertEquals("PURCHASE", logs.get(0).getReason());
        assertEquals(-priceOf(item), logs.get(0).getDelta());
    }

    @Test
    @DisplayName("金币不足时购买失败且背包不变化")
    void buyFailsWhenCoinsNotEnough() {
        User user = newUser();
        Item item = cheapestItem();
        userMapper.addCoins(user.getId(), -50);
        assertEquals(0, coinService.balance(user.getId()));

        assertBiz(() -> shopService.buy(user.getId(), item.getId()), "金币不足");
        assertNull(userItemMapper.findOne(user.getId(), item.getId()));
        assertEquals(0, coinService.balance(user.getId()));
    }

    @Test
    @DisplayName("已下架道具不能购买")
    void buyFailsWhenItemOffShelf() {
        User user = newUser();
        Item item = cheapestItem();
        itemService.toggle(item.getId());

        assertBiz(() -> shopService.buy(user.getId(), item.getId()), "已下架");
        assertEquals(50, coinService.balance(user.getId()));
    }

    @Test
    @DisplayName("已下架道具仍可从背包使用")
    void offShelfItemCanStillBeUsed() {
        User user = newUser();
        Pet pet = newPet(user);
        Item item = cheapestItem();
        shopService.buy(user.getId(), item.getId());
        itemService.toggle(item.getId());

        petService.useItem(pet.getId(), user.getId(), item.getId());
        assertEquals(0, userItemMapper.findOne(user.getId(), item.getId()).getQuantity());
        assertEquals("ITEM", careDiaryMapper.findLatestByPet(pet.getId()).getActionType());
    }

    @Test
    @DisplayName("售价必须大于 0")
    void itemPriceMustBePositive() {
        Item item = new Item();
        item.setName("免费道具");
        item.setDescription("测试用");
        item.setHungerDelta(1);
        item.setMoodDelta(1);
        item.setHealthDelta(1);
        item.setPrice(0);
        assertBiz(() -> itemService.save(item), "1 到 9999");
    }

    @Test
    @DisplayName("属性已满时不再获得经验、亲密度与金币")
    void fullStatsInteractionDoesNotFarmGrowth() {
        User user = newUser();
        Pet pet = newPet(user);
        pet.setHunger(100);
        pet.setMood(100);
        pet.setHealth(100);
        petMapper.updateAttributes(pet);

        petService.feed(pet.getId(), user.getId());

        Pet after = petMapper.findById(pet.getId());
        assertEquals(0, after.getExp());
        assertEquals(5, after.getIntimacy());
        assertEquals(50, coinService.balance(user.getId()));
    }

    @Test
    @DisplayName("互动奖励每 2 金币一次，每日封顶 20 金币")
    void interactionRewardHasDailyLimit() {
        User user = newUser();
        Pet pet = newPet(user);

        for (int i = 0; i < 10; i++) {
            petService.feed(pet.getId(), user.getId());
        }
        assertEquals(70, coinService.balance(user.getId()));

        petService.feed(pet.getId(), user.getId());
        assertEquals(70, coinService.balance(user.getId()), "超过每日上限后不再发放金币");
    }
}
