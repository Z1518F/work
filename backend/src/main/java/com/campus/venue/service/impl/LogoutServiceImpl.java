package com.campus.venue.service.impl;

import com.campus.venue.security.JwtAuthenticationFilter;
import com.campus.venue.security.JwtTokenProvider;
import com.campus.venue.service.LogoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;

/**
 * 退出登录：把令牌的 jti 写入 Redis 黑名单，键的过期时间等于令牌剩余有效期。
 */
@Service
@RequiredArgsConstructor
public class LogoutServiceImpl implements LogoutService {

    private final JwtTokenProvider tokenProvider;
    private final StringRedisTemplate redisTemplate;

    @Override
    public void logout(String token) {
        if (!StringUtils.hasText(token)) {
            return;
        }
        long remaining = tokenProvider.getRemainingMillis(token);
        if (remaining > 0) {                                    // 键到期后由 Redis 自动清理
            String key = JwtAuthenticationFilter.BLACKLIST_PREFIX + tokenProvider.getJti(token);
            redisTemplate.opsForValue().set(key, "1", Duration.ofMillis(remaining));
        }
    }
}
