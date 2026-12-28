package com.campus.venue.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campus.venue.common.BusinessException;
import com.campus.venue.common.ErrorCode;
import com.campus.venue.dto.RoleSaveDTO;
import com.campus.venue.entity.SysPermission;
import com.campus.venue.entity.SysRole;
import com.campus.venue.mapper.SysPermissionMapper;
import com.campus.venue.mapper.SysRoleMapper;
import com.campus.venue.mapper.SysRolePermissionMapper;
import com.campus.venue.service.SysRoleService;
import com.campus.venue.vo.PermissionVO;
import com.campus.venue.vo.RoleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 角色与权限管理：角色增改、权限分配。权限不缓存，角色权限修改后用户下一次请求即时生效。
 */
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl implements SysRoleService {

    private static final String SUPER_ADMIN_CODE = "SUPER_ADMIN";

    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysRolePermissionMapper rolePermissionMapper;

    @Override
    public List<RoleVO> list() {
        return roleMapper.selectList(Wrappers.lambdaQuery(SysRole.class).orderByAsc(SysRole::getId))
                .stream()
                .map(role -> {
                    RoleVO vo = RoleVO.from(role);
                    vo.setPermissionIds(rolePermissionMapper.selectPermIdsByRoleId(role.getId()));
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<PermissionVO> listPermissions() {
        return permissionMapper.selectList(Wrappers.lambdaQuery(SysPermission.class).orderByAsc(SysPermission::getId))
                .stream().map(PermissionVO::from).collect(Collectors.toList());
    }

    @Override
    public void create(RoleSaveDTO dto) {
        String code = dto.getCode().trim().toUpperCase();
        if (roleMapper.existsByCode(code)) {
            throw new BusinessException(ErrorCode.ROLE_CODE_EXISTS);
        }
        SysRole role = new SysRole();
        role.setCode(code);
        role.setName(dto.getName().trim());
        role.setDescription(dto.getDescription());
        role.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        roleMapper.insert(role);
    }

    @Override
    public void update(Long id, RoleSaveDTO dto) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "角色不存在");
        }
        String code = dto.getCode().trim().toUpperCase();
        if (SUPER_ADMIN_CODE.equals(role.getCode())) {
            if (Integer.valueOf(0).equals(dto.getStatus()) || !SUPER_ADMIN_CODE.equals(code)) {
                throw new BusinessException(ErrorCode.ADMIN_PROTECTED, "内置超级管理员角色不可停用或修改编码");
            }
        }
        if (roleMapper.existsByCodeExcluding(code, id)) {
            throw new BusinessException(ErrorCode.ROLE_CODE_EXISTS);
        }
        role.setCode(code);
        role.setName(dto.getName().trim());
        role.setDescription(dto.getDescription());
        role.setStatus(dto.getStatus() == null ? role.getStatus() : dto.getStatus());
        roleMapper.updateById(role);
    }

    @Override
    @Transactional
    public void assignPermissions(Long id, List<Long> permissionIds) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "角色不存在");
        }
        if (SUPER_ADMIN_CODE.equals(role.getCode())) {
            throw new BusinessException(ErrorCode.ADMIN_PROTECTED, "内置超级管理员角色固定拥有全部权限，不可修改");
        }
        Set<Long> distinctIds = new LinkedHashSet<>(permissionIds);
        for (Long permissionId : distinctIds) {
            if (permissionMapper.selectById(permissionId) == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "权限不存在：" + permissionId);
            }
        }
        rolePermissionMapper.deleteByRoleId(id);
        for (Long permissionId : distinctIds) {
            rolePermissionMapper.insertRow(id, permissionId);
        }
    }
}
