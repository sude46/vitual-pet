package com.petdiary.service.impl;

import com.petdiary.constant.CoinReason;
import com.petdiary.entity.CoinLog;
import com.petdiary.entity.User;
import com.petdiary.exception.BizException;
import com.petdiary.mapper.CoinLogMapper;
import com.petdiary.mapper.UserMapper;
import com.petdiary.service.CoinService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CoinServiceImpl implements CoinService {

    private static final int INTERACT_REWARD = 2;
    private static final int INTERACT_DAILY_LIMIT = 20;

    private final UserMapper userMapper;
    private final CoinLogMapper coinLogMapper;

    public CoinServiceImpl(UserMapper userMapper, CoinLogMapper coinLogMapper) {
        this.userMapper = userMapper;
        this.coinLogMapper = coinLogMapper;
    }

    @Override
    public int balance(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        return user.getCoins() == null ? 0 : user.getCoins();
    }

    @Override
    @Transactional
    public void earn(Long userId, int amount, String reason, String refType, Long refId) {
        if (amount <= 0) {
            return;
        }
        doEarn(userId, amount, reason, refType, refId);
    }

    @Override
    @Transactional
    public void spend(Long userId, int amount, String reason, String refType, Long refId) {
        if (amount <= 0) {
            throw new BizException("扣款金额不合法");
        }
        User user = userMapper.findByIdForUpdate(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        int coins = user.getCoins() == null ? 0 : user.getCoins();
        if (coins < amount) {
            throw new BizException("金币不足，当前余额 " + coins);
        }
        userMapper.addCoins(userId, -amount);
        insertLog(userId, -amount, reason, refType, refId, coins - amount);
    }

    @Override
    @Transactional
    public void earnForInteraction(Long userId) {
        int today = coinLogMapper.sumToday(userId, CoinReason.INTERACT);
        if (today >= INTERACT_DAILY_LIMIT) {
            return;
        }
        int amount = Math.min(INTERACT_REWARD, INTERACT_DAILY_LIMIT - today);
        doEarn(userId, amount, CoinReason.INTERACT, null, null);
    }

    @Override
    public List<CoinLog> logs(Long userId, int limit) {
        return coinLogMapper.findByUser(userId, Math.max(1, Math.min(limit, 50)));
    }

    private void doEarn(Long userId, int amount, String reason, String refType, Long refId) {
        User user = userMapper.findByIdForUpdate(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        int coins = user.getCoins() == null ? 0 : user.getCoins();
        userMapper.addCoins(userId, amount);
        insertLog(userId, amount, reason, refType, refId, coins + amount);
    }

    private void insertLog(Long userId, int delta, String reason, String refType,
                           Long refId, int balanceAfter) {
        CoinLog log = new CoinLog();
        log.setUserId(userId);
        log.setDelta(delta);
        log.setReason(reason);
        log.setRefType(refType);
        log.setRefId(refId);
        log.setBalanceAfter(balanceAfter);
        coinLogMapper.insert(log);
    }
}
