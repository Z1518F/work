package com.campus.venue.service;

import com.campus.venue.common.PageResult;
import com.campus.venue.dto.UserCreateDTO;
import com.campus.venue.dto.UserQuery;
import com.campus.venue.dto.UserUpdateDTO;
import com.campus.venue.vo.UserVO;

import java.util.List;

public interface SysUserService {

    PageResult<UserVO> page(UserQuery query);

    void create(UserCreateDTO dto);

    void update(Long id, UserUpdateDTO dto);

    void assignRoles(Long id, List<Long> roleIds);
}
