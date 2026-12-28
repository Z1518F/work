package com.campus.venue.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 角色-权限关联（联合主键 role_id + permission_id）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SysRolePermission {

    private Long roleId;

    private Long permissionId;

    private LocalDateTime createdAt;
}
