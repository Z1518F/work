package com.campus.venue.controller;

import com.campus.venue.common.R;
import com.campus.venue.dto.LoginDTO;
import com.campus.venue.dto.RegisterDTO;
import com.campus.venue.security.JwtTokenProvider;
import com.campus.venue.service.AuthService;
import com.campus.venue.service.LogoutService;
import com.campus.venue.vo.CurrentUserVO;
import com.campus.venue.vo.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "认证与个人权限")
public class AuthController {

    private final AuthService authService;
    private final LogoutService logoutService;
    private final JwtTokenProvider tokenProvider;

    @PostMapping("/register")
    @Operation(summary = "注册账号（默认分配 USER 角色）")
    public R<Void> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return R.ok();
    }

    @PostMapping("/login")
    @Operation(summary = "登录，返回 Token、用户信息、角色编码与权限编码")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return R.ok(authService.login(dto));
    }

    @PostMapping("/logout")
    @Operation(summary = "退出登录，将当前令牌的 jti 写入 Redis 黑名单")
    public R<Void> logout(HttpServletRequest request) {
        logoutService.logout(tokenProvider.resolveToken(request));
        return R.ok();
    }

    @GetMapping("/me")
    @Operation(summary = "查询当前用户信息、角色列表与权限列表")
    public R<CurrentUserVO> me() {
        return R.ok(authService.currentUser());
    }
}
