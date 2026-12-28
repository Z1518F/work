package com.campus.venue.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.venue.entity.SysPermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 权限查询：selectRoleCodes 与 selectPermCodes 的 SQL 定义在 resources/mapper/SysPermissionMapper.xml
 */
@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    List<String> selectRoleCodes(@Param("userId") Long userId);

    List<String> selectPermCodes(@Param("userId") Long userId);
}
