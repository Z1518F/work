package com.campus.venue.service.impl;

import com.campus.venue.entity.SysUser;
import com.campus.venue.mapper.SysPermissionMapper;
import com.campus.venue.mapper.SysUserMapper;
import com.campus.venue.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 每次请求由 JwtAuthenticationFilter 调用：按令牌中的用户 ID 从数据库重新加载用户、角色与权限。
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper userMapper;
    private final SysPermissionMapper permissionMapper;

    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        long id;
        try {
            id = Long.parseLong(userId);
        } catch (NumberFormatException e) {
            throw new UsernameNotFoundException("用户不存在");
        }
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new DisabledException("账号已被禁用");
        }
        return new LoginUser(user, permissionMapper.selectRoleCodes(id), permissionMapper.selectPermCodes(id));
    }
}
