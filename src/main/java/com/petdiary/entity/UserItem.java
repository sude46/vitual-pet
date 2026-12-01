package com.petdiary.entity;

/**
 * 用户道具（背包）
 */
public class UserItem {

    private Long id;
    private Long userId;
    private Long itemId;
    private Integer quantity;

    /** 联表展示字段 */
    private String itemName;
    private String description;
    private String imagePath;
    private Integer hungerDelta;
    private Integer moodDelta;
    private Integer healthDelta;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Integer getHungerDelta() {
        return hungerDelta;
    }

    public void setHungerDelta(Integer hungerDelta) {
        this.hungerDelta = hungerDelta;
    }

    public Integer getMoodDelta() {
        return moodDelta;
    }

    public void setMoodDelta(Integer moodDelta) {
        this.moodDelta = moodDelta;
    }

    public Integer getHealthDelta() {
        return healthDelta;
    }

    public void setHealthDelta(Integer healthDelta) {
        this.healthDelta = healthDelta;
    }
}
