package com.commerce.service;

import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

  private final StringRedisTemplate redisTemplate;

  public void blacklistToken(String token, long ttlMillis) {
    redisTemplate.opsForValue().set("blacklist:" + token, "true", ttlMillis, TimeUnit.MILLISECONDS);
  }

  public boolean isBlacklisted(String token) {
    return Boolean.TRUE.equals(redisTemplate.hasKey("blacklist:" + token));
  }
}