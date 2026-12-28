package com.campus.venue.security;

import com.campus.venue.service.impl.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器：解析令牌、校验 Redis 黑名单，并从数据库重新加载用户与权限。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String BLACKLIST_PREFIX = "auth:blacklist:";

    private final JwtTokenProvider tokenProvider;
    private final StringRedisTemplate redisTemplate;
    private final UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {
        String token = tokenProvider.resolveToken(request);       // 读取 Bearer Token
        if (StringUtils.hasText(token) && tokenProvider.validate(token)) {
            String jti = tokenProvider.getJti(token);
            boolean revoked;
            try {
                revoked = Boolean.TRUE.equals(redisTemplate.hasKey(BLACKLIST_PREFIX + jti));
            } catch (Exception e) {
                // Redis 不可用时按失败关闭（fail-closed）处理：保持未认证状态，后续返回 401
                log.warn("Redis 不可用，无法校验令牌黑名单: {}", e.getMessage());
                revoked = true;
            }
            if (!revoked) {
                try {
                    String userId = String.valueOf(tokenProvider.getUserId(token));
                    // 每次请求都从数据库重新加载用户与权限，保证权限修改即时生效
                    UserDetails details = userDetailsService.loadUserByUsername(userId);
                    var auth = new UsernamePasswordAuthenticationToken(
                            details, null, details.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } catch (Exception e) {
                    // 用户不存在、账号被禁用等情况：不抛出异常，保持未认证状态，由入口点返回 401
                    log.debug("令牌对应用户无效: {}", e.getMessage());
                    SecurityContextHolder.clearContext();
                }
            }
        }
        chain.doFilter(request, response);
    }
}
