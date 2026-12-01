package com.petdiary.service;

import com.petdiary.entity.Achievement;

import java.util.List;
import java.util.Map;

public interface AchievementService {

    /** 按当前数据刷新成就解锁状态，并返回成长统计数据 */
    Map<String, Integer> refresh(Long userId);

    List<Achievement> listForUser(Long userId);
}
