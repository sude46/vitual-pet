package com.petdiary;

import com.petdiary.entity.OwnerJournal;
import com.petdiary.entity.Pet;
import com.petdiary.entity.User;
import com.petdiary.util.PageResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JournalServiceTest extends BaseServiceTest {

    private OwnerJournal findByTitle(User user, Pet pet, String title) {
        return journalService.mineByPet(user.getId(), pet.getId()).stream()
                .filter(j -> title.equals(j.getTitle()))
                .findFirst()
                .orElse(null);
    }

    private boolean squareContains(String title) {
        for (int page = 1; page <= 5; page++) {
            PageResult<OwnerJournal> result = journalService.square(page, 100);
            if (result.getList().stream().anyMatch(j -> title.equals(j.getTitle()))) {
                return true;
            }
            if (!result.isHasNext()) {
                break;
            }
        }
        return false;
    }

    @Test
    @DisplayName("公开心得先进入待审核，审核通过后才出现在广场")
    void publicJournalNeedsAudit() {
        User user = newUser();
        Pet pet = newPet(user);
        String title = "测试心得" + System.nanoTime();
        journalService.create(user.getId(), pet.getId(), title, "这是正文内容", 1);

        OwnerJournal journal = findByTitle(user, pet, title);
        assertNotNull(journal);
        assertEquals("PENDING", journal.getAuditStatus());
        assertEquals(1, journal.getIsPublic());
        assertFalse(squareContains(title));

        journalService.audit(journal.getId(), true, null);
        assertEquals("APPROVED", findByTitle(user, pet, title).getAuditStatus());
        assertTrue(squareContains(title));
    }

    @Test
    @DisplayName("私密心得不会出现在广场")
    void privateJournalNotInSquare() {
        User user = newUser();
        Pet pet = newPet(user);
        String title = "私密心得" + System.nanoTime();
        journalService.create(user.getId(), pet.getId(), title, "只给自己看", 0);

        OwnerJournal journal = findByTitle(user, pet, title);
        assertEquals("PRIVATE", journal.getAuditStatus());
        assertEquals(0, journal.getIsPublic());
        assertFalse(squareContains(title));
    }

    @Test
    @DisplayName("驳回必须填写原因，填写后状态变为已驳回")
    void rejectRequiresReason() {
        User user = newUser();
        Pet pet = newPet(user);
        String title = "待驳回" + System.nanoTime();
        journalService.create(user.getId(), pet.getId(), title, "内容", 1);
        OwnerJournal journal = findByTitle(user, pet, title);

        assertBiz(() -> journalService.audit(journal.getId(), false, "  "), "驳回请填写原因");
        journalService.audit(journal.getId(), false, "与宠物主题无关");
        OwnerJournal rejected = findByTitle(user, pet, title);
        assertEquals("REJECTED", rejected.getAuditStatus());
        assertEquals("与宠物主题无关", rejected.getRejectReason());
    }

    @Test
    @DisplayName("私密心得改为公开后重新进入待审核")
    void updateToPublicResetsAuditStatus() {
        User user = newUser();
        Pet pet = newPet(user);
        String title = "修改心得" + System.nanoTime();
        journalService.create(user.getId(), pet.getId(), title, "第一版", 0);
        OwnerJournal journal = findByTitle(user, pet, title);
        assertEquals("PRIVATE", journal.getAuditStatus());

        journalService.update(journal.getId(), user.getId(), title, "第二版", 1);
        OwnerJournal updated = findByTitle(user, pet, title);
        assertEquals("PENDING", updated.getAuditStatus());
        assertEquals("第二版", updated.getContent());
    }

    @Test
    @DisplayName("不能给他人的宠物写心得")
    void cannotWriteJournalForOthersPet() {
        User owner = newUser();
        User other = newUser();
        Pet pet = newPet(owner);
        assertBiz(() -> journalService.create(other.getId(), pet.getId(), "越权", "内容", 1),
                "只能为自己的宠物写心得");
    }

    @Test
    @DisplayName("标题为空时不能保存心得")
    void blankTitleRejected() {
        User user = newUser();
        Pet pet = newPet(user);
        assertBiz(() -> journalService.create(user.getId(), pet.getId(), "  ", "内容", 1), "标题不能为空");
    }

    @Test
    @DisplayName("我的心得列表只返回本人的记录")
    void mineOnlyContainsOwnJournals() {
        User user = newUser();
        Pet pet = newPet(user);
        String title = "本人心得" + System.nanoTime();
        journalService.create(user.getId(), pet.getId(), title, "内容", 0);

        List<OwnerJournal> mine = journalService.mine(user.getId(), 1, 50).getList();
        assertTrue(mine.stream().allMatch(j -> user.getId().equals(j.getUserId())));
        assertTrue(mine.stream().anyMatch(j -> title.equals(j.getTitle())));
    }
}
