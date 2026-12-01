package com.petdiary.service.impl;

import com.petdiary.entity.CareDiary;
import com.petdiary.entity.InnerDiary;
import com.petdiary.entity.InnerTemplate;
import com.petdiary.entity.Pet;
import com.petdiary.mapper.CareDiaryMapper;
import com.petdiary.mapper.InnerDiaryMapper;
import com.petdiary.mapper.InnerTemplateMapper;
import com.petdiary.mapper.PetMapper;
import com.petdiary.service.HandbookService;
import com.petdiary.service.SettlementService;
import com.petdiary.util.StatusUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 定时结算：属性随时间下降，并按规则生成只读的宠物内心日记。
 */
@Service
public class SettlementServiceImpl implements SettlementService {

    private static final Logger log = LoggerFactory.getLogger(SettlementServiceImpl.class);

    private final PetMapper petMapper;
    private final CareDiaryMapper careDiaryMapper;
    private final InnerDiaryMapper innerDiaryMapper;
    private final InnerTemplateMapper innerTemplateMapper;
    private final HandbookService handbookService;

    @Value("${pet.settle.interval.ms:300000}")
    private long intervalMs;

    public SettlementServiceImpl(PetMapper petMapper, CareDiaryMapper careDiaryMapper,
                                 InnerDiaryMapper innerDiaryMapper, InnerTemplateMapper innerTemplateMapper,
                                 HandbookService handbookService) {
        this.petMapper = petMapper;
        this.careDiaryMapper = careDiaryMapper;
        this.innerDiaryMapper = innerDiaryMapper;
        this.innerTemplateMapper = innerTemplateMapper;
        this.handbookService = handbookService;
    }

    @Scheduled(fixedDelayString = "${pet.settle.interval.ms:300000}",
            initialDelayString = "${pet.settle.initial.delay.ms:30000}")
    public void scheduledSettle() {
        int changed = settleAll();
        log.info("定时结算完成，发生变化的宠物数：{}", changed);
    }

    @Override
    @Transactional
    public int settleAll() {
        LocalDateTime now = LocalDateTime.now();
        List<Pet> pets = petMapper.findAllForSettle();
        int changedCount = 0;
        for (Pet pet : pets) {
            if (settleOne(pet, now)) {
                changedCount++;
            }
        }
        return changedCount;
    }

    private boolean settleOne(Pet pet, LocalDateTime now) {
        long intervalMinutes = Math.max(1, intervalMs / 60000);
        int steps = 1;
        if (pet.getLastSettleTime() != null) {
            long elapsed = Duration.between(pet.getLastSettleTime(), now).toMinutes();
            steps = (int) Math.min(6, Math.max(1, elapsed / intervalMinutes));
        }

        int beforeHunger = pet.getHunger();
        int beforeMood = pet.getMood();
        int beforeHealth = pet.getHealth();
        String beforeStatus = pet.getStatus();

        boolean recentlyInteracted = pet.getLastInteractTime() != null
                && pet.getLastInteractTime().isAfter(now.minusMinutes(intervalMinutes));
        if (!recentlyInteracted) {
            for (int i = 0; i < steps; i++) {
                pet.setHunger(StatusUtil.clamp(pet.getHunger() - 5));
                if (pet.getHunger() < 30) {
                    pet.setMood(StatusUtil.clamp(pet.getMood() - 3));
                    pet.setHealth(StatusUtil.clamp(pet.getHealth() - 3));
                }
            }
        }
        pet.setStatus(StatusUtil.derive(pet.getHunger(), pet.getMood(), pet.getHealth()));
        pet.setLastSettleTime(now);
        petMapper.updateAttributes(pet);
        handbookService.record(pet.getOwnerId(), "STATUS", pet.getStatus());

        boolean changed = beforeHunger != pet.getHunger()
                || beforeMood != pet.getMood()
                || beforeHealth != pet.getHealth()
                || (beforeStatus != null && !beforeStatus.equals(pet.getStatus()));

        InnerDiary latest = innerDiaryMapper.findLatestByPet(pet.getId());
        boolean diaryDue = latest == null
                || latest.getCreateTime() == null
                || latest.getCreateTime().isBefore(now.minusMinutes(intervalMinutes));
        if (changed || diaryDue) {
            createInnerDiary(pet, now, intervalMinutes);
        }
        return changed;
    }

    private void createInnerDiary(Pet pet, LocalDateTime now, long intervalMinutes) {
        String tag = chooseTag(pet, now, intervalMinutes);
        List<InnerTemplate> templates = innerTemplateMapper.findEnabledByTag(tag);
        String content;
        if (templates.isEmpty()) {
            templates = innerTemplateMapper.findEnabledByTag(StatusUtil.NORMAL);
        }
        if (templates.isEmpty()) {
            content = "今天也安静地待着，等主人来看我。";
        } else {
            content = templates.get(ThreadLocalRandom.current().nextInt(templates.size())).getContent();
        }
        InnerDiary diary = new InnerDiary();
        diary.setPetId(pet.getId());
        diary.setRuleTag(tag);
        diary.setContent(content);
        innerDiaryMapper.insert(diary);
    }

    /**
     * 按属性区间和最近一次互动类型选择模板标签
     */
    private String chooseTag(Pet pet, LocalDateTime now, long intervalMinutes) {
        if (pet.getHealth() < 30) {
            return StatusUtil.WEAK;
        }
        CareDiary latestCare = careDiaryMapper.findLatestByPet(pet.getId());
        if (latestCare != null && latestCare.getCreateTime() != null
                && latestCare.getCreateTime().isAfter(now.minusMinutes(intervalMinutes * 2))) {
            String action = latestCare.getActionType();
            if ("FEED".equals(action)) {
                return "FED";
            }
            if ("PLAY".equals(action)) {
                return "PLAY";
            }
            if ("ITEM".equals(action)) {
                return "ITEM";
            }
        }
        if (pet.getHunger() < 30) {
            return StatusUtil.HUNGRY;
        }
        if (pet.getMood() > 80) {
            return "HAPPY";
        }
        if (pet.getLastInteractTime() == null
                || pet.getLastInteractTime().isBefore(now.minusMinutes(intervalMinutes * 3))) {
            return "MISS";
        }
        return StatusUtil.NORMAL;
    }
}
