package com.petdiary;

import com.petdiary.entity.OwnerJournal;
import com.petdiary.entity.Pet;
import com.petdiary.entity.User;
import com.petdiary.service.ReportService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CascadeDeleteTest extends BaseServiceTest {

    @Autowired
    private ReportService reportService;

    @Autowired
    private DataSource dataSource;

    @Test
    @DisplayName("删除用户时级联清理宠物、日记、背包、图鉴、成就与举报")
    void deleteUserCleansAllRelatedRows() {
        User user = newUser();
        Pet pet = newPet(user);
        journalService.create(user.getId(), pet.getId(), "测试心得", "内容", 1);
        List<OwnerJournal> journals = journalService.mineByPet(user.getId(), pet.getId());
        Long journalId = journals.get(0).getId();

        reportService.submit(user.getId(), "PET", pet.getId(), "测试举报宠物");
        reportService.submit(user.getId(), "JOURNAL", journalId, "测试举报心得");
        achievementService.refresh(user.getId());

        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        assertTrue(count(jdbc, "SELECT COUNT(*) FROM user_item WHERE user_id = ?", user.getId()) > 0);
        assertTrue(count(jdbc, "SELECT COUNT(*) FROM handbook WHERE user_id = ?", user.getId()) > 0);
        assertTrue(count(jdbc, "SELECT COUNT(*) FROM user_achievement WHERE user_id = ?", user.getId()) > 0);
        assertEquals(2, count(jdbc, "SELECT COUNT(*) FROM report WHERE reporter_id = ?", user.getId()));

        userService.delete(user.getId(), 999999L);

        assertNull(userService.get(user.getId()));
        assertEquals(0, count(jdbc, "SELECT COUNT(*) FROM pet WHERE owner_id = ?", user.getId()));
        assertEquals(0, count(jdbc, "SELECT COUNT(*) FROM care_diary WHERE user_id = ?", user.getId()));
        assertEquals(0, count(jdbc, "SELECT COUNT(*) FROM inner_diary WHERE pet_id = ?", pet.getId()));
        assertEquals(0, count(jdbc, "SELECT COUNT(*) FROM owner_journal WHERE user_id = ?", user.getId()));
        assertEquals(0, count(jdbc, "SELECT COUNT(*) FROM user_item WHERE user_id = ?", user.getId()));
        assertEquals(0, count(jdbc, "SELECT COUNT(*) FROM handbook WHERE user_id = ?", user.getId()));
        assertEquals(0, count(jdbc, "SELECT COUNT(*) FROM user_achievement WHERE user_id = ?", user.getId()));
        assertEquals(0, count(jdbc, "SELECT COUNT(*) FROM report WHERE reporter_id = ?", user.getId()));
        assertEquals(0, count(jdbc, "SELECT COUNT(*) FROM report WHERE target_type = 'PET' AND target_id = ?", pet.getId()));
        assertEquals(0, count(jdbc, "SELECT COUNT(*) FROM report WHERE target_type = 'JOURNAL' AND target_id = ?", journalId));
    }

    private int count(JdbcTemplate jdbc, String sql, Object arg) {
        Integer value = jdbc.queryForObject(sql, Integer.class, arg);
        return value == null ? 0 : value;
    }
}
