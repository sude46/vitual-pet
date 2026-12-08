package com.petdiary.constant;

/** 宠物状态：与数据库 pet.status 保持一致。 */
public final class PetStatus {
    public static final String NORMAL = "NORMAL";
    public static final String HUNGRY = "HUNGRY";
    public static final String LOW = "LOW";
    public static final String WEAK = "WEAK";

    private PetStatus() {
    }
}
