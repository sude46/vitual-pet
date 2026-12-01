package com.petdiary.service;

public interface SettlementService {

    /**
     * 结算全部宠物状态，返回发生变化的宠物数量
     */
    int settleAll();

    /**
     * 定时任务入口（每 5 分钟一次）
     */
    void scheduledSettle();
}
