package com.petdiary.service.impl;

import com.petdiary.entity.Achievement;
import com.petdiary.mapper.AchievementMapper;
import com.petdiary.service.AchievementService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AchievementServiceImpl implements AchievementService {

    private final AchievementMapper achievementMapper;

    public AchievementServiceImpl(AchievementMapper achievementMapper) {
        this.achievementMapper = achievementMapper;
    }

    @Override
    @Transactional
    public Map<String, Integer> refresh(Long userId) {
        int pets = achievementMapper.countPets(userId);
        int maxLevel = achievementMapper.maxLevel(userId);
        int maxIntimacy = achievementMapper.maxIntimacy(userId);
        int care = achievementMapper.countCare(userId);
        int journals = achievementMapper.countApprovedJournals(userId);
        int species = achievementMapper.countSpecies(userId);

        List<Achievement> all = achievementMapper.findAll();
        for (Achievement a : all) {
            if (meets(a.getCode(), pets, maxLevel, maxIntimacy, care, journals, species)) {
                achievementMapper.unlock(userId, a.getId());
            }
        }

        int unlocked = 0;
        for (Achievement a : achievementMapper.findByUser(userId)) {
            if (a.isUnlocked()) {
                unlocked++;
            }
        }

        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("pets", pets);
        stats.put("maxLevel", maxLevel);
        stats.put("maxIntimacy", maxIntimacy);
        stats.put("care", care);
        stats.put("journals", journals);
        stats.put("species", species);
        stats.put("unlocked", unlocked);
        stats.put("total", all.size());
        return stats;
    }

    @Override
    public List<Achievement> listForUser(Long userId) {
        return achievementMapper.findByUser(userId);
    }

    private boolean meets(String code, int pets, int maxLevel, int maxIntimacy,
                          int care, int journals, int species) {
        if (code == null) {
            return false;
        }
        switch (code) {
            case "FIRST_HOME":
                return pets >= 1;
            case "LEVEL_5":
                return maxLevel >= 5;
            case "CARE_20":
                return care >= 20;
            case "JOURNAL_3":
                return journals >= 3;
            case "SPECIES_3":
                return species >= 3;
            case "INTIMACY_100":
                return maxIntimacy >= 100;
            default:
                return false;
        }
    }
}
