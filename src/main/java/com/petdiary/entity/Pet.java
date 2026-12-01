package com.petdiary.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 宠物
 */
public class Pet {

    private Long id;
    private Long ownerId;
    private Long speciesId;
    private String nickname;
    private Integer hunger;
    private Integer mood;
    private Integer health;
    private Integer exp;
    private Integer level;
    private Integer intimacy;
    private String roomTheme;
    private String accessory;
    private String collarColor;
    private String roomProps;
    private String status;
    private LocalDateTime lastInteractTime;
    private LocalDateTime lastSettleTime;
    private LocalDateTime createTime;
    private Integer isPublic;

    /** 联表展示字段 */
    private String ownerName;
    private String speciesName;
    private String speciesImage;
    private String speciesModelKey;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public Long getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(Long speciesId) {
        this.speciesId = speciesId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Integer getHunger() {
        return hunger;
    }

    public void setHunger(Integer hunger) {
        this.hunger = hunger;
    }

    public Integer getMood() {
        return mood;
    }

    public void setMood(Integer mood) {
        this.mood = mood;
    }

    public Integer getHealth() {
        return health;
    }

    public void setHealth(Integer health) {
        this.health = health;
    }

    public Integer getExp() {
        return exp;
    }

    public void setExp(Integer exp) {
        this.exp = exp;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Integer getIntimacy() {
        return intimacy;
    }

    public void setIntimacy(Integer intimacy) {
        this.intimacy = intimacy;
    }

    public String getRoomTheme() {
        return roomTheme;
    }

    public void setRoomTheme(String roomTheme) {
        this.roomTheme = roomTheme;
    }

    public String getAccessory() {
        return accessory;
    }

    public void setAccessory(String accessory) {
        this.accessory = accessory;
    }

    public String getCollarColor() {
        return collarColor;
    }

    public void setCollarColor(String collarColor) {
        this.collarColor = collarColor;
    }

    public String getRoomProps() {
        return roomProps;
    }

    public void setRoomProps(String roomProps) {
        this.roomProps = roomProps;
    }

    /** 头饰中文名，用于页面展示 */
    public String getAccessoryText() {
        if (accessory == null) {
            return "无";
        }
        switch (accessory) {
            case "bow":
                return "蝴蝶结";
            case "beret":
                return "贝雷帽";
            case "straw":
                return "小草帽";
            case "glasses":
                return "圆框眼镜";
            case "wreath":
                return "花环";
            case "star":
                return "星星发夹";
            default:
                return "无";
        }
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getLastInteractTime() {
        return lastInteractTime;
    }

    public void setLastInteractTime(LocalDateTime lastInteractTime) {
        this.lastInteractTime = lastInteractTime;
    }

    public LocalDateTime getLastSettleTime() {
        return lastSettleTime;
    }

    public void setLastSettleTime(LocalDateTime lastSettleTime) {
        this.lastSettleTime = lastSettleTime;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public Integer getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Integer isPublic) {
        this.isPublic = isPublic;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getSpeciesName() {
        return speciesName;
    }

    public void setSpeciesName(String speciesName) {
        this.speciesName = speciesName;
    }

    public String getSpeciesImage() {
        return speciesImage;
    }

    public void setSpeciesImage(String speciesImage) {
        this.speciesImage = speciesImage;
    }

    public String getSpeciesModelKey() {
        return speciesModelKey;
    }

    public void setSpeciesModelKey(String speciesModelKey) {
        this.speciesModelKey = speciesModelKey;
    }

    public String getStatusText() {
        return com.petdiary.util.StatusUtil.text(status);
    }

    public String getStatusCss() {
        return com.petdiary.util.StatusUtil.cssClass(status);
    }

    /** 当前等级升级所需经验 */
    public int getExpNeed() {
        int lv = level == null || level < 1 ? 1 : level;
        return 60 + (lv - 1) * 30;
    }

    /** 当前等级经验百分比，用于进度条 */
    public int getExpPercent() {
        int need = getExpNeed();
        int value = exp == null ? 0 : exp;
        return Math.max(0, Math.min(100, value * 100 / need));
    }

    /** 等级称号 */
    public String getLevelTitle() {
        int lv = level == null || level < 1 ? 1 : level;
        if (lv >= 9) {
            return "家人";
        } else if (lv >= 7) {
            return "挚友";
        } else if (lv >= 5) {
            return "亲密";
        } else if (lv >= 3) {
            return "熟悉";
        }
        return "初识";
    }

    /** 陪伴天数（含领养当天） */
    public long getCompanionDays() {
        if (createTime == null) {
            return 1;
        }
        long days = ChronoUnit.DAYS.between(createTime.toLocalDate(), LocalDate.now()) + 1;
        return Math.max(1, days);
    }
}
