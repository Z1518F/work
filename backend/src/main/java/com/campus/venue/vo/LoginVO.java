package com.campus.venue.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginVO {

    /** JWT 访问令牌 */
    private String token;

    /** 有效期（秒） */
    private long expiresIn;

    private UserVO user;

    private List<String> roles;

    private List<String> permissions;
}
