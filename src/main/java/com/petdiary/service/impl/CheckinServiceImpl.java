package com.petdiary.service.impl;

import com.petdiary.constant.CoinReason;
import com.petdiary.entity.DailyCheckin;
import com.petdiary.exception.BizException;
import com.petdiary.mapper.DailyCheckinMapper;
import com.petdiary.service.CheckinService;
import com.petdiary.service.CoinService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class CheckinServiceImpl implements CheckinService {

    private static final int DAILY_REWARD = 10;

    private final DailyCheckinMapper checkinMapper;
    private final CoinService coinService;

    public CheckinServiceImpl(DailyCheckinMapper checkinMapper, CoinService coinService) {
        this.checkinMapper = checkinMapper;
        this.coinService = coinService;
    }

    @Override
    public boolean checkedInToday(Long userId) {
        return checkinMapper.countToday(userId) > 0;
    }

    @Override
    @Transactional
    public int checkIn(Long userId) {
        if (checkinMapper.countToday(userId) > 0) {
            throw new BizException("今天已经签到过了，明天再来吧");
        }
        DailyCheckin checkin = new DailyCheckin();
        checkin.setUserId(userId);
        checkin.setCheckinDate(LocalDate.now());
        checkin.setReward(DAILY_REWARD);
        try {
            checkinMapper.insert(checkin);
        } catch (DuplicateKeyException e) {
            throw new BizException("今天已经签到过了，明天再来吧");
        }
        coinService.earn(userId, DAILY_REWARD, CoinReason.CHECKIN, "CHECKIN", null);
        return DAILY_REWARD;
    }
}
