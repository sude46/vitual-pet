package com.petdiary;

import com.petdiary.entity.CareDiary;
import com.petdiary.entity.Pet;
import com.petdiary.entity.PetSpecies;
import com.petdiary.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetServiceTest extends BaseServiceTest {

    @Test
    @DisplayName("领养后属性、等级与初始状态正确，并生成领养日记")
    void adoptCreatesPetWithDefaults() {
        User owner = newUser();
        Pet pet = newPet(owner);

        Pet saved = petMapper.findById(pet.getId());
        assertEquals(owner.getId(), saved.getOwnerId());
        assertEquals(80, saved.getHunger());
        assertEquals(80, saved.getMood());
        assertEquals(80, saved.getHealth());
        assertEquals(1, saved.getLevel());
        assertEquals(0, saved.getExp());
        assertEquals(5, saved.getIntimacy());
        assertEquals("cream", saved.getRoomTheme());
        assertEquals(0, saved.getIsPublic());
        assertEquals("NORMAL", saved.getStatus());

        CareDiary latest = careDiaryMapper.findLatestByPet(pet.getId());
        assertNotNull(latest);
        assertEquals("ADOPT", latest.getActionType());
    }

    @Test
    @DisplayName("喂食增加属性、经验与亲密度")
    void feedIncreasesAttributes() {
        Pet pet = newPet(newUser());
        petService.feed(pet.getId(), pet.getOwnerId());

        Pet after = petMapper.findById(pet.getId());
        assertEquals(95, after.getHunger());
        assertEquals(82, after.getMood());
        assertEquals(85, after.getHealth());
        assertEquals(12, after.getExp());
        assertEquals(8, after.getIntimacy());
        assertEquals("FEED", careDiaryMapper.findLatestByPet(pet.getId()).getActionType());
    }

    @Test
    @DisplayName("连续互动 5 次后升到 2 级")
    void levelUpAfterFiveInteractions() {
        Pet pet = newPet(newUser());
        for (int i = 0; i < 5; i++) {
            petService.feed(pet.getId(), pet.getOwnerId());
        }

        Pet after = petMapper.findById(pet.getId());
        assertEquals(2, after.getLevel());
        assertEquals(0, after.getExp());
        assertEquals(20, after.getIntimacy());
        assertEquals(100, after.getHunger());
    }

    @Test
    @DisplayName("玩耍提升心情、消耗少量健康")
    void playChangesAttributes() {
        Pet pet = newPet(newUser());
        petService.play(pet.getId(), pet.getOwnerId());

        Pet after = petMapper.findById(pet.getId());
        assertEquals(75, after.getHunger());
        assertEquals(95, after.getMood());
        assertEquals(78, after.getHealth());
        assertEquals(12, after.getExp());
    }

    @Test
    @DisplayName("每人最多领养 3 只宠物")
    void adoptLimitIsThree() {
        User owner = newUser();
        for (int i = 0; i < 3; i++) {
            newPet(owner);
        }
        PetSpecies fourth = newSpecies();
        assertBiz(() -> petService.adopt(owner.getId(), fourth.getId(), "第四只"), "每人最多领养 3 只宠物");
    }

    @Test
    @DisplayName("停用的宠物种类不能领养")
    void cannotAdoptDisabledSpecies() {
        User owner = newUser();
        PetSpecies species = newSpecies();
        speciesService.toggle(species.getId());
        assertBiz(() -> petService.adopt(owner.getId(), species.getId(), "停用种类"), "该宠物种类不存在或已停用");
    }

    @Test
    @DisplayName("不能操作他人的宠物")
    void cannotOperateOthersPet() {
        User owner = newUser();
        User other = newUser();
        Pet pet = newPet(owner);
        assertBiz(() -> petService.feed(pet.getId(), other.getId()), "无权操作他人的宠物");
    }

    @Test
    @DisplayName("装扮最多 4 件，非法装饰与项圈被拒绝")
    void dressValidation() {
        Pet pet = newPet(newUser());
        petService.updateDress(pet.getId(), pet.getOwnerId(),
                new String[]{"bow", "beret", "star", "bell"}, "mint", new String[]{"ball", "yarn"});

        Pet saved = petMapper.findById(pet.getId());
        assertEquals("bow,beret,star,bell", saved.getAccessory());
        assertEquals("mint", saved.getCollarColor());
        assertEquals("ball,yarn", saved.getRoomProps());

        assertBiz(() -> petService.updateDress(pet.getId(), pet.getOwnerId(),
                new String[]{"bow", "beret", "star", "bell", "scarf"}, "mint", null), "最多佩戴 4 件");
        assertBiz(() -> petService.updateDress(pet.getId(), pet.getOwnerId(),
                new String[]{"bow"}, "rainbow", null), "项圈颜色不合法");
        assertBiz(() -> petService.updateDress(pet.getId(), pet.getOwnerId(),
                new String[]{"crown"}, "mint", null), "装饰不合法");
    }

    @Test
    @DisplayName("小屋主题只能切换为三种预设主题")
    void roomThemeValidation() {
        Pet pet = newPet(newUser());
        petService.updateRoomTheme(pet.getId(), pet.getOwnerId(), "night");
        assertEquals("night", petMapper.findById(pet.getId()).getRoomTheme());
        assertBiz(() -> petService.updateRoomTheme(pet.getId(), pet.getOwnerId(), "pink"), "小屋主题不合法");
    }

    @Test
    @DisplayName("公开与取消公开宠物")
    void togglePublic() {
        Pet pet = newPet(newUser());
        petService.togglePublic(pet.getId(), pet.getOwnerId());
        assertEquals(1, petMapper.findById(pet.getId()).getIsPublic());
        petService.togglePublic(pet.getId(), pet.getOwnerId());
        assertEquals(0, petMapper.findById(pet.getId()).getIsPublic());
    }

    @Test
    @DisplayName("亲密度排行榜只包含公开宠物")
    void rankingContainsOnlyPublicPets() {
        User owner = newUser();
        User other = newUser();
        Pet publicPet = newPet(owner);
        Pet privatePet = newPet(other);
        petService.togglePublic(publicPet.getId(), owner.getId());

        List<Pet> ranking = petService.topByIntimacy(500);
        List<Long> ids = ranking.stream().map(Pet::getId).collect(Collectors.toList());
        assertTrue(ids.contains(publicPet.getId()));
        assertFalse(ids.contains(privatePet.getId()));

        List<Long> publicIds = petService.listPublic().stream().map(Pet::getId).collect(Collectors.toList());
        assertTrue(publicIds.contains(publicPet.getId()));
        assertFalse(publicIds.contains(privatePet.getId()));
    }
}
