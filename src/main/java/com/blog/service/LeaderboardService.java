package com.blog.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class LeaderboardService {

    private static final String KEY = "leaderboard";
    private final RedisTemplate<String, String> redisTemplate;

    public LeaderboardService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private int pointsOf(String action) {
        return switch (action) {
            case "LIKE" -> 1;
            case "COMMENT" -> 2;
            case "FAVORITE" -> 3;
            default -> 0;
        };
    }

    public void addScore(Long userId, String action) {
        redisTemplate.opsForZSet().incrementScore(KEY, userId.toString(), pointsOf(action));
    }

    public void deductScore(Long userId, String action) {
        redisTemplate.opsForZSet().incrementScore(KEY, userId.toString(), -pointsOf(action));
    }

    /** 获取前 N 名: [(userId, score), ...] */
    public List<Map.Entry<Long, Double>> getTopN(int n) {
        Set<ZSetOperations.TypedTuple<String>> set =
            redisTemplate.opsForZSet().reverseRangeWithScores(KEY, 0, n - 1);
        if (set == null) return List.of();
        List<Map.Entry<Long, Double>> result = new ArrayList<>();
        for (ZSetOperations.TypedTuple<String> t : set) {
            result.add(Map.entry(Long.valueOf(t.getValue()), t.getScore()));
        }
        return result;
    }

    /** 获取某用户分数 */
    public double getScore(Long userId) {
        Double score = redisTemplate.opsForZSet().score(KEY, userId.toString());
        return score == null ? 0 : score;
    }

    /** 获取某用户排名 (从 1 开始) */
    public Long getRank(Long userId) {
        Long rank = redisTemplate.opsForZSet().reverseRank(KEY, userId.toString());
        return rank == null ? 0 : rank + 1;
    }
}
