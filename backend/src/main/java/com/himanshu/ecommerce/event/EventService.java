package com.himanshu.ecommerce.event;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EventService {

    private static final String ALL = "events:all";
    private static final String PURCHASES = "user:%s:purchases";
    private static final String VIEWS = "user:%s:views";
    private static final String PAIR = "pair:%s:%s";

    private final RedisTemplate<String, String> redis;

    public EventService(@Qualifier("redisTemplate") RedisTemplate<String, String> redis) {
        this.redis = redis;
    }

    public void record(BehaviorEvent e) {
        if (e.getProductId() == null || e.getType() == null) return;
        redis.opsForList().leftPush(ALL, e.getProductId() + "|" + e.getType() + "|" + e.getUserId());
        redis.opsForList().trim(ALL, 0, 4999);

        String uid = e.getUserId();
        if (uid == null) return;

        if ("PURCHASE".equalsIgnoreCase(e.getType())) {
            String key = PURCHASES.formatted(uid);
            Set<String> prev = redis.opsForSet().members(key);
            if (prev != null) {
                for (String other : prev) {
                    redis.opsForValue().increment(PAIR.formatted(e.getProductId(), other));
                    redis.opsForValue().increment(PAIR.formatted(other, e.getProductId()));
                }
            }
            redis.opsForSet().add(key, e.getProductId());
        } else {
            redis.opsForSet().add(VIEWS.formatted(uid), e.getProductId());
        }
    }

    public List<String> alsoBuy(String productId) {
        Set<String> keys = redis.keys(PAIR.formatted(productId, "*"));
        Map<String, Double> scores = new HashMap<>();
        if (keys != null) {
            for (String k : keys) {
                String other = k.substring((PAIR.formatted(productId, "")).length());
                String score = redis.opsForValue().get(k);
                if (score != null) scores.put(other, Double.parseDouble(score));
            }
        }
        return scores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(10).map(Map.Entry::getKey).collect(Collectors.toList());
    }

    public Set<String> userHistory(String uid, boolean purchasesOnly) {
        String key = (purchasesOnly ? PURCHASES : VIEWS).formatted(uid);
        Set<String> members = redis.opsForSet().members(key);
        return members != null ? members : Collections.emptySet();
    }
}