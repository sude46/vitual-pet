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
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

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
    private final TransactionTemplate transactionTemplate;

    @Value("${pet.settle.interval.ms:300000}")
    private long intervalMs;

    /** 单次结算最多补算的周期数，默认 288（5 分钟一次约等于 1 天） */
    @Value("${pet.settle.max.steps:288}")
    private int maxSteps;

    /** 内心日记的最小生成间隔，默认 60 分钟，避免每 5 分钟刷一条 */
    @Value("${pet.inner.diary.interval.minutes:60}")
    private long innerDiaryIntervalMinutes;

    public SettlementServiceImpl(PetMapper petMapper, CareDiaryMapper careDiaryMapper,
                                 InnerDiaryMapper innerDiaryMapper, InnerTemplateMapper innerTemplateMapper,
                                 HandbookService handbookService,
                                 PlatformTransactionManager transactionManager) {
        this.petMapper = petMapper;
        this.careDiaryMapper = careDiaryMapper;
        this.innerDiaryMapper = innerDiaryMapper;
        this.innerTemplateMapper = innerTemplateMapper;
        this.handbookService = handbookService;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Scheduled(fixedDelayString = "${pet.settle.interval.ms:300000}",
            initialDelayString = "${pet.settle.initial.delay.ms:30000}")
    public void scheduledSettle() {
        int changed = settleAll();
        log.info("定时结算完成，发生变化的宠物数：{}", changed);
    }

    @Override
    public int settleAll() {
        LocalDateTime now = LocalDateTime.now();
        List<Pet> pets = petMapper.findAllForSettle();
        int changedCount = 0;
        for (Pet pet : pets) {
            try {
                Boolean changed = transactionTemplate.execute(status -> settleOne(pet, now));
                if (Boolean.TRUE.equals(changed)) {
                    changedCount++;
                }
            } catch (Exception e) {
                log.error("宠物 {} 结算失败", pet.getId(), e);
            }
        }
        return changedCount;
    }

    private boolean settleOne(Pet pet, LocalDateTime now) {
        long intervalMinutes = Math.max(1, intervalMs / 60000);
        int steps = 1;
        if (pet.getLastSettleTime() != null) {
            long elapsed = Duration.between(pet.getLastSettleTime(), now).toMinutes();
            steps = (int) Math.min(maxSteps, Math.max(1, elapsed / intervalMinutes));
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

        // 只更新结算相关字段，并用旧值做条件更新，避免覆盖结算期间用户刚完成的互动
        LocalDateTime expectedSettleTime = pet.getLastSettleTime();
        pet.setLastSettleTime(now);
        int updated = petMapper.updateSettlement(pet, expectedSettleTime);
        if (updated == 0) {
            // 宠物在结算期间被互动/被其他实例结算，本轮放弃，防止覆盖新数据
            return false;
        }
        handbookService.record(pet.getOwnerId(), "STATUS", pet.getStatus());

        boolean changed = beforeHunger != pet.getHunger()
                || beforeMood != pet.getMood()
                || beforeHealth != pet.getHealth()
                || (beforeStatus != null && !beforeStatus.equals(pet.getStatus()));

        InnerDiary latest = innerDiaryMapper.findLatestByPet(pet.getId());
        boolean diaryDue = latest == null
                || latest.getCreateTime() == null
                || latest.getCreateTime().isBefore(now.minusMinutes(innerDiaryIntervalMinutes));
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
