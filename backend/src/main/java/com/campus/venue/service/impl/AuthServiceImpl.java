package com.campus.venue.service.impl;

import com.campus.venue.common.BusinessException;
import com.campus.venue.common.ErrorCode;
import com.campus.venue.common.SecurityUtils;
import com.campus.venue.dto.LoginDTO;
import com.campus.venue.dto.RegisterDTO;
import com.campus.venue.entity.SysUser;
import com.campus.venue.mapper.SysPermissionMapper;
import com.campus.venue.mapper.SysRoleMapper;
import com.campus.venue.mapper.SysUserMapper;
import com.campus.venue.security.JwtTokenProvider;
import com.campus.venue.security.LoginUser;
import com.campus.venue.service.AuthService;
import com.campus.venue.vo.CurrentUserVO;
import com.campus.venue.vo.LoginVO;
import com.campus.venue.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 注册、登录与当前用户信息。注册时新用户默认分配 USER 角色；密码使用 BCrypt 加盐哈希存储。
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String DEFAULT_ROLE_CODE = "USER";

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final PasswordEncoder passwordEncoder;          // BCryptPasswordEncoder
    private final JwtTokenProvider tokenProvider;

    @Override
    @Transactional
    public void register(RegisterDTO dto) {
        if (userMapper.existsByUsername(dto.getUsername())) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS);
        }
        if (userMapper.existsByEmail(dto.getEmail())) {
            throw new BusinessException(ErrorCode.EMAIL_EXISTS);
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword())); // 随机盐 + 哈希
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setStatus(1);
        userMapper.insert(user);
        userMapper.insertUserRole(user.getId(), roleMapper.selectIdByCode(DEFAULT_ROLE_CODE));
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        SysUser user = userMapper.selectByUsername(dto.getUsername());
        // 用户不存在与密码错误返回同一提示，防止账号枚举
        boolean matched = user != null && passwordEncoder.matches(
                dto.getPassword(), user.getPasswordHash());
        if (!matched) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }
        if (user.getStatus() == null || user.getStatus() == 0) {
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
        }
        String token = tokenProvider.generateToken(user.getId(), user.getUsername());
        return new LoginVO(token, tokenProvider.getExpiresIn(), UserVO.from(user),
                permissionMapper.selectRoleCodes(user.getId()),
                permissionMapper.selectPermCodes(user.getId()));
    }

    @Override
    public CurrentUserVO currentUser() {
        LoginUser current = SecurityUtils.currentUser();
        SysUser user = userMapper.selectById(current.getUserId());
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        // 角色与权限取自本次请求实时加载的 LoginUser，权限修改后下一次请求即可生效
        return new CurrentUserVO(UserVO.from(user), current.getRoles(), current.getPermissions());
    }
}
