package com.petdiary.mapper;

import com.petdiary.entity.Achievement;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AchievementMapper {

    List<Achievement> findAll();

    List<Achievement> findByUser(@Param("userId") Long userId);

    int unlock(@Param("userId") Long userId, @Param("achievementId") Integer achievementId);

    int countPets(@Param("userId") Long userId);

    int maxLevel(@Param("userId") Long userId);

    int maxIntimacy(@Param("userId") Long userId);

    int countCare(@Param("userId") Long userId);

    int countApprovedJournals(@Param("userId") Long userId);

    int countSpecies(@Param("userId") Long userId);

    int deleteByUser(Long userId);
}
