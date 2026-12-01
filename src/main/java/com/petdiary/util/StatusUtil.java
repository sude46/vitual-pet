package com.petdiary.util;

/**
 * 宠物状态与动作文案工具
 */
public final class StatusUtil {

    public static final String NORMAL = "NORMAL";
    public static final String HUNGRY = "HUNGRY";
    public static final String LOW = "LOW";
    public static final String WEAK = "WEAK";

    private StatusUtil() {
    }

    /**
     * 按属性推导状态：虚弱 > 饥饿 > 低落 > 正常
     */
    public static String derive(int hunger, int mood, int health) {
        if (health < 30) {
            return WEAK;
        }
        if (hunger < 30) {
            return HUNGRY;
        }
        if (mood < 30) {
            return LOW;
        }
        return NORMAL;
    }

    public static String text(String status) {
        if (status == null) {
            return "正常";
        }
        switch (status) {
            case HUNGRY:
                return "饥饿";
            case LOW:
                return "低落";
            case WEAK:
                return "虚弱";
            default:
                return "正常";
        }
    }

    public static String cssClass(String status) {
        if (status == null) {
            return "normal";
        }
        switch (status) {
            case HUNGRY:
                return "hungry";
            case LOW:
                return "low";
            case WEAK:
                return "weak";
            default:
                return "normal";
        }
    }

    public static String actionText(String actionType) {
        if (actionType == null) {
            return "系统记录";
        }
        switch (actionType) {
            case "ADOPT":
                return "领养";
            case "FEED":
                return "喂食";
            case "PLAY":
                return "玩耍";
            case "ITEM":
                return "使用道具";
            case "SYSTEM":
                return "系统结算";
            default:
                return "系统记录";
        }
    }

    public static String auditText(String auditStatus) {
        if (auditStatus == null) {
            return "私密";
        }
        switch (auditStatus) {
            case "PENDING":
                return "待审核";
            case "APPROVED":
                return "已通过";
            case "REJECTED":
                return "已驳回";
            default:
                return "私密";
        }
    }

    public static int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }
}
