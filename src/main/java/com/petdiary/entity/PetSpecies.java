package com.petdiary.entity;

import java.time.LocalDateTime;

/**
 * 宠物种类
 */
public class PetSpecies {

    private Long id;
    private String name;
    private String modelKey;
    private String description;
    private Integer initHunger;
    private Integer initMood;
    private Integer initHealth;
    private String imagePath;
    private Integer enabled;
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

    public String getModelKey() {
        return modelKey;
    }

    public void setModelKey(String modelKey) {
        this.modelKey = modelKey;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getInitHunger() {
        return initHunger;
    }

    public void setInitHunger(Integer initHunger) {
        this.initHunger = initHunger;
    }

    public Integer getInitMood() {
        return initMood;
    }

    public void setInitMood(Integer initMood) {
        this.initMood = initMood;
    }

    public Integer getInitHealth() {
        return initHealth;
    }

    public void setInitHealth(Integer initHealth) {
        this.initHealth = initHealth;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Integer getEnabled() {
        return enabled;
    }

    public void setEnabled(Integer enabled) {
        this.enabled = enabled;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
