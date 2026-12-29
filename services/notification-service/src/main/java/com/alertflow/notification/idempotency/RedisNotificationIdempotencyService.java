package com.alertflow.notification.idempotency;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RedisNotificationIdempotencyService
        implements NotificationIdempotencyService {

    private static final String KEY_PREFIX =
            "alertflow:notification:processed:";

    private static final Duration TTL =
            Duration.ofDays(7);

    private final StringRedisTemplate redisTemplate;

    public RedisNotificationIdempotencyService(
            StringRedisTemplate redisTemplate
    ) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean alreadyProcessed(
            String notificationId
    ) {

        String key = buildKey(notificationId);

        Boolean exists =
                redisTemplate.hasKey(key);

        return Boolean.TRUE.equals(exists);
    }

    @Override
    public void markAsProcessed(
            String notificationId
    ) {

        String key = buildKey(notificationId);

        redisTemplate.opsForValue()
                .set(
                        key,
                        "processed",
                        TTL
                );
    }

    private String buildKey(
            String notificationId
    ) {

        return KEY_PREFIX + notificationId;
    }
}