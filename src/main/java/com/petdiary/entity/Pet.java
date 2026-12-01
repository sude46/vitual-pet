package com.petdiary.entity;

import java.time.LocalDateTime;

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
}
