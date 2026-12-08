package com.petdiary.service;

import com.petdiary.exception.BizException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录失败限制：同一用户名 + IP 连续失败达到阈值后锁定一段时间。
 * 单机内存实现，适合课程项目；多实例部署需换成 Redis。
 */
@Component
public class LoginAttemptService {

    @Value("${login.max.attempts:5}")
    private int maxAttempts = 5;

    @Value("${login.lock.minutes:10}")
    private int lockMinutes = 10;

    /** 超过该时长未再失败的记录会被清理，避免随机用户名撑大内存 */
    @Value("${login.attempt.idle.minutes:60}")
    private int idleMinutes = 60;

    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    public void checkAllowed(String key) {
        Attempt attempt = attempts.get(key);
        if (attempt == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (attempt.lockedUntil > now) {
            long minutes = Math.max(1, (attempt.lockedUntil - now + 59999) / 60000);
            throw new BizException("登录失败次数过多，请 " + minutes + " 分钟后再试");
        }
        if (attempt.lockedUntil > 0) {
            attempts.remove(key);
        }
    }

    public void onFailure(String key) {
        long now = System.currentTimeMillis();
        attempts.compute(key, (k, old) -> {
            Attempt next = old == null ? new Attempt() : old;
            if (next.lockedUntil > 0 && next.lockedUntil <= now) {
                next = new Attempt();
            }
            next.count++;
            next.lastAttempt = now;
            if (next.count >= maxAttempts) {
                next.lockedUntil = now + lockMinutes * 60000L;
            }
            return next;
        });
    }

    public void onSuccess(String key) {
        attempts.remove(key);
    }

    /** 定期清理过期/长期未使用的记录，防止内存无限增长 */
    @Scheduled(fixedDelayString = "${login.attempt.cleanup.ms:600000}")
    public void cleanup() {
        long now = System.currentTimeMillis();
        long idleCutoff = now - idleMinutes * 60000L;
        attempts.entrySet().removeIf(e -> {
            Attempt a = e.getValue();
            return a.lockedUntil <= now && a.lastAttempt < idleCutoff;
        });
    }

    public static String key(String username, String ip) {
        String name = username == null ? "" : username.trim().toLowerCase();
        return name + "|" + (ip == null ? "" : ip);
    }

    private static class Attempt {
        private int count;
        private long lockedUntil;
        private long lastAttempt;
    }
}
