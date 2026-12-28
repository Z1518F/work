package com.campus.venue.service;

public interface LogoutService {

    /** 将当前令牌的 jti 写入 Redis 黑名单，TTL 等于令牌剩余有效期 */
    void logout(String token);
}
