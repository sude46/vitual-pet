package com.petdiary;

import com.petdiary.entity.Pet;
import com.petdiary.entity.PetSpecies;
import com.petdiary.entity.User;
import com.petdiary.exception.BizException;
import com.petdiary.mapper.CareDiaryMapper;
import com.petdiary.mapper.InnerDiaryMapper;
import com.petdiary.mapper.PetMapper;
import com.petdiary.service.AchievementService;
import com.petdiary.service.JournalService;
import com.petdiary.service.PetService;
import com.petdiary.service.SettlementService;
import com.petdiary.service.SpeciesService;
import com.petdiary.service.UserService;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 服务层集成测试基类：启动真实的 Spring + MyBatis + MySQL 环境。
 * 每个测试方法运行在事务中，结束后回滚，不会污染演示数据。
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(locations = "classpath:test-context.xml")
@Transactional
public abstract class BaseServiceTest {

    @Autowired
    protected UserService userService;
    @Autowired
    protected PetService petService;
    @Autowired
    protected SpeciesService speciesService;
    @Autowired
    protected JournalService journalService;
    @Autowired
    protected AchievementService achievementService;
    @Autowired
    protected SettlementService settlementService;

    @Autowired
    protected PetMapper petMapper;
    @Autowired
    protected CareDiaryMapper careDiaryMapper;
    @Autowired
    protected InnerDiaryMapper innerDiaryMapper;

    protected String uniqueName() {
        return "t" + (System.nanoTime() % 1000000000L);
    }

    protected PetSpecies newSpecies() {
        PetSpecies species = new PetSpecies();
        species.setName("测试种类" + (System.nanoTime() % 100000));
        species.setModelKey("cat");
        species.setDescription("集成测试用种类");
        species.setInitHunger(80);
        species.setInitMood(80);
        species.setInitHealth(80);
        speciesService.save(species);
        return species;
    }

    protected User newUser() {
        String username = uniqueName();
        userService.register(username, "123456", "测试用户");
        return userService.login(username, "123456");
    }

    protected Pet newPet(User owner) {
        PetSpecies species = newSpecies();
        return petService.adopt(owner.getId(), species.getId(), "测试宠物");
    }

    protected void assertBiz(Runnable action, String expectedFragment) {
        BizException e = assertThrows(BizException.class, action::run);
        assertTrue(e.getMessage().contains(expectedFragment),
                "异常信息应包含：" + expectedFragment + "，实际为：" + e.getMessage());
    }
}
