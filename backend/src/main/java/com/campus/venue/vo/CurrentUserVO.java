package com.campus.venue.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * /api/auth/me 响应：当前用户信息、角色编码列表与权限编码列表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CurrentUserVO {

    private UserVO user;

    private List<String> roles;

    private List<String> permissions;
}
