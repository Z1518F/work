package com.campus.venue.service;

import com.campus.venue.dto.RoleSaveDTO;
import com.campus.venue.vo.PermissionVO;
import com.campus.venue.vo.RoleVO;

import java.util.List;

public interface SysRoleService {

    List<RoleVO> list();

    List<PermissionVO> listPermissions();

    void create(RoleSaveDTO dto);

    void update(Long id, RoleSaveDTO dto);

    void assignPermissions(Long id, List<Long> permissionIds);
}
