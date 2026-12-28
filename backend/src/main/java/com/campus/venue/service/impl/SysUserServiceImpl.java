package com.campus.venue.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.venue.common.BusinessException;
import com.campus.venue.common.ErrorCode;
import com.campus.venue.common.PageResult;
import com.campus.venue.common.SecurityUtils;
import com.campus.venue.dto.UserCreateDTO;
import com.campus.venue.dto.UserQuery;
import com.campus.venue.dto.UserUpdateDTO;
import com.campus.venue.entity.SysRole;
import com.campus.venue.entity.SysUser;
import com.campus.venue.mapper.SysRoleMapper;
import com.campus.venue.mapper.SysUserMapper;
import com.campus.venue.mapper.SysUserRoleMapper;
import com.campus.venue.service.SysUserService;
import com.campus.venue.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户管理：分页查询、新增、修改、启用/禁用、分配角色
 */
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {

    private static final String BUILTIN_ADMIN = "admin";
    private static final String SUPER_ADMIN_CODE = "SUPER_ADMIN";

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public PageResult<UserVO> page(UserQuery query) {
        LambdaQueryWrapper<SysUser> wrapper = Wrappers.lambdaQuery(SysUser.class)
                .and(StringUtils.hasText(query.getKeyword()), w -> w
                        .like(SysUser::getUsername, query.getKeyword())
                        .or().like(SysUser::getRealName, query.getKeyword())
                        .or().like(SysUser::getEmail, query.getKeyword()))
                .eq(query.getStatus() != null, SysUser::getStatus, query.getStatus())
                .orderByAsc(SysUser::getId);
        Page<SysUser> page = userMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        List<UserVO> records = page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize(), page.getPages());
    }

    private UserVO toVO(SysUser user) {
        UserVO vo = UserVO.from(user);
        vo.setRoleIds(roleMapper.selectRoleIdsByUserId(user.getId()));
        vo.setRoleNames(roleMapper.selectRoleNamesByUserId(user.getId()));
        return vo;
    }

    @Override
    @Transactional
    public void create(UserCreateDTO dto) {
        if (userMapper.existsByUsername(dto.getUsername())) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS);
        }
        if (StringUtils.hasText(dto.getEmail()) && userMapper.existsByEmail(dto.getEmail().trim())) {
            throw new BusinessException(ErrorCode.EMAIL_EXISTS);
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setEmail(StringUtils.hasText(dto.getEmail()) ? dto.getEmail().trim() : null);
        user.setPhone(dto.getPhone());
        user.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        userMapper.insert(user);
        for (Long roleId : new LinkedHashSet<>(dto.getRoleIds())) {
            if (roleMapper.selectById(roleId) == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "角色不存在：" + roleId);
            }
            userRoleMapper.insertRow(user.getId(), roleId);
        }
    }

    @Override
    @Transactional
    public void update(Long id, UserUpdateDTO dto) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        // 受保护账号：内置管理员与当前登录账号不能被禁用
        if (Integer.valueOf(0).equals(dto.getStatus())
                && (BUILTIN_ADMIN.equals(user.getUsername()) || id.equals(SecurityUtils.currentUserId()))) {
            throw new BusinessException(ErrorCode.ADMIN_PROTECTED, "不能禁用内置管理员或当前登录账号");
        }
        String email = StringUtils.hasText(dto.getEmail()) ? dto.getEmail().trim() : null;
        if (email != null && userMapper.existsByEmailExcluding(email, id)) {
            throw new BusinessException(ErrorCode.EMAIL_EXISTS);
        }
        user.setRealName(dto.getRealName());
        user.setEmail(email);
        user.setPhone(dto.getPhone());
        user.setStatus(dto.getStatus());
        userMapper.updateById(user);
    }

    @Override
    @Transactional
    public void assignRoles(Long id, List<Long> roleIds) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        Set<Long> distinctIds = new LinkedHashSet<>(roleIds);
        if (BUILTIN_ADMIN.equals(user.getUsername())
                && !distinctIds.contains(roleMapper.selectIdByCode(SUPER_ADMIN_CODE))) {
            throw new BusinessException(ErrorCode.ADMIN_PROTECTED, "内置管理员必须保留超级管理员角色");
        }
        for (Long roleId : distinctIds) {
            SysRole role = roleMapper.selectById(roleId);
            if (role == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "角色不存在：" + roleId);
            }
        }
        userRoleMapper.deleteByUserId(id);
        for (Long roleId : distinctIds) {
            userRoleMapper.insertRow(id, roleId);
        }
    }
}
