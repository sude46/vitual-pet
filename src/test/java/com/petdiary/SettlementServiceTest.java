package com.petdiary;

import com.petdiary.entity.Pet;
import com.petdiary.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettlementServiceTest extends BaseServiceTest {

    private Pet reloadAndSet(Pet pet, int hunger, int mood, int health,
                             LocalDateTime lastInteract, LocalDateTime lastSettle) {
        Pet db = petMapper.findById(pet.getId());
        db.setHunger(hunger);
        db.setMood(mood);
        db.setHealth(health);
        db.setLastInteractTime(lastInteract);
        db.setLastSettleTime(lastSettle);
        petMapper.updateAttributes(db);
        return db;
    }

    @Test
    @DisplayName("长时间未互动时结算降低饥饿值，并生成内心日记")
    void settleDecaysInactivePet() {
        User user = newUser();
        Pet pet = newPet(user);
        LocalDateTime now = LocalDateTime.now();
        reloadAndSet(pet, 80, 80, 80, now.minusMinutes(30), now.minusMinutes(16));

        settlementService.settleAll();

        Pet after = petMapper.findById(pet.getId());
        int decline = 80 - after.getHunger();
        assertTrue(decline >= 10 && decline <= 20, "一次结算应下降 2-4 个周期的饥饿值，实际下降 " + decline);
        assertNotNull(after.getLastSettleTime());
        assertNotNull(innerDiaryMapper.findLatestByPet(pet.getId()));
    }

    @Test
    @DisplayName("刚互动过的宠物本轮不衰减")
    void recentInteractionSkipsDecay() {
        User user = newUser();
        Pet pet = newPet(user);
        LocalDateTime now = LocalDateTime.now();
        reloadAndSet(pet, 80, 80, 80, now, now.minusMinutes(16));

        settlementService.settleAll();

        assertEquals(80, petMapper.findById(pet.getId()).getHunger());
    }

    @Test
    @DisplayName("属性不会降到 0 以下，饥饿时心情与健康额外下降")
    void settleClampsAttributesAtZero() {
        User user = newUser();
        Pet pet = newPet(user);
        LocalDateTime now = LocalDateTime.now();
        reloadAndSet(pet, 3, 50, 50, now.minusHours(2), now.minusHours(2));

        settlementService.settleAll();

        Pet after = petMapper.findById(pet.getId());
        assertEquals(0, after.getHunger());
        assertEquals(32, after.getMood());
        assertEquals(32, after.getHealth());
    }
}
