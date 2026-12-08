package com.petdiary.service;

import com.petdiary.exception.BizException;
import org.springframework.beans.factory.annotation.Value;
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
            if (next.count >= maxAttempts) {
                next.lockedUntil = now + lockMinutes * 60000L;
            }
            return next;
        });
    }

    public void onSuccess(String key) {
        attempts.remove(key);
    }

    public static String key(String username, String ip) {
        String name = username == null ? "" : username.trim().toLowerCase();
        return name + "|" + (ip == null ? "" : ip);
    }

    private static class Attempt {
        private int count;
        private long lockedUntil;
    }
}
