package com.petdiary.entity;

import java.time.LocalDateTime;

/**
 * 道具
 */
public class Item {

    private Long id;
    private String name;
    private String description;
    private Integer hungerDelta;
    private Integer moodDelta;
    private Integer healthDelta;
    private Integer price;
    private String imagePath;
    private Integer onShelf;
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Integer getOnShelf() {
        return onShelf;
    }

    public void setOnShelf(Integer onShelf) {
        this.onShelf = onShelf;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
