package com.petdiary.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatusUtilTest {

    @Test
    @DisplayName("状态优先级：虚弱 > 饥饿 > 低落 > 正常")
    void derivePriority() {
        assertEquals(StatusUtil.WEAK, StatusUtil.derive(10, 10, 10));
        assertEquals(StatusUtil.WEAK, StatusUtil.derive(80, 80, 29));
        assertEquals(StatusUtil.HUNGRY, StatusUtil.derive(29, 80, 80));
        assertEquals(StatusUtil.HUNGRY, StatusUtil.derive(29, 10, 80));
        assertEquals(StatusUtil.LOW, StatusUtil.derive(80, 29, 80));
        assertEquals(StatusUtil.NORMAL, StatusUtil.derive(30, 30, 30));
    }

    @Test
    @DisplayName("属性值统一裁剪到 0-100")
    void clampRange() {
        assertEquals(0, StatusUtil.clamp(-12));
        assertEquals(0, StatusUtil.clamp(0));
        assertEquals(75, StatusUtil.clamp(75));
        assertEquals(100, StatusUtil.clamp(100));
        assertEquals(100, StatusUtil.clamp(250));
    }

    @Test
    @DisplayName("状态、动作与审核文案映射")
    void textMapping() {
        assertEquals("饥饿", StatusUtil.text(StatusUtil.HUNGRY));
        assertEquals("低落", StatusUtil.text(StatusUtil.LOW));
        assertEquals("虚弱", StatusUtil.text(StatusUtil.WEAK));
        assertEquals("正常", StatusUtil.text(null));

        assertEquals("喂食", StatusUtil.actionText("FEED"));
        assertEquals("玩耍", StatusUtil.actionText("PLAY"));
        assertEquals("使用道具", StatusUtil.actionText("ITEM"));
        assertEquals("领养", StatusUtil.actionText("ADOPT"));
        assertEquals("系统记录", StatusUtil.actionText("OTHER"));

        assertEquals("待审核", StatusUtil.auditText("PENDING"));
        assertEquals("已通过", StatusUtil.auditText("APPROVED"));
        assertEquals("已驳回", StatusUtil.auditText("REJECTED"));
        assertEquals("私密", StatusUtil.auditText("PRIVATE"));
    }
}
