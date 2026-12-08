package com.petdiary.service;

import com.petdiary.entity.CoinLog;

import java.util.List;

public interface CoinService {

    int balance(Long userId);

    void earn(Long userId, int amount, String reason, String refType, Long refId);

    void spend(Long userId, int amount, String reason, String refType, Long refId);

    /** 互动奖励，每天有上限。 */
    void earnForInteraction(Long userId);

    List<CoinLog> logs(Long userId, int limit);
}
