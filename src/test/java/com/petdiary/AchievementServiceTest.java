package com.petdiary;

import com.petdiary.entity.Achievement;
import com.petdiary.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AchievementServiceTest extends BaseServiceTest {

    private Achievement findByCode(List<Achievement> list, String code) {
        return list.stream().filter(a -> code.equals(a.getCode())).findFirst().orElse(null);
    }

    @Test
    @DisplayName("领养第一只宠物后解锁“安家啦”，重复刷新不会重复记录")
    void unlockFirstHomeIdempotently() {
        User user = newUser();
        newPet(user);

        Map<String, Integer> stats = achievementService.refresh(user.getId());
        assertEquals(1, stats.get("pets"));

        List<Achievement> achievements = achievementService.listForUser(user.getId());
        Achievement firstHome = findByCode(achievements, "FIRST_HOME");
        assertNotNull(firstHome);
        assertTrue(firstHome.isUnlocked());

        achievementService.refresh(user.getId());
        List<Achievement> again = achievementService.listForUser(user.getId());
        long count = again.stream().filter(a -> "FIRST_HOME".equals(a.getCode())).count();
        assertEquals(1, count);
    }

    @Test
    @DisplayName("拥有 3 种不同宠物后解锁“毛孩子之家”")
    void unlockThreeSpecies() {
        User user = newUser();
        newPet(user);
        newPet(user);
        newPet(user);

        achievementService.refresh(user.getId());
        List<Achievement> achievements = achievementService.listForUser(user.getId());
        Achievement speciesThree = findByCode(achievements, "SPECIES_3");
        assertNotNull(speciesThree);
        assertTrue(speciesThree.isUnlocked());
    }
}
