package com.campus.venue.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.venue.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    @Select("SELECT id FROM sys_role WHERE code = #{code} LIMIT 1")
    Long selectIdByCode(@Param("code") String code);

    @Select("SELECT COUNT(*) > 0 FROM sys_role WHERE code = #{code}")
    boolean existsByCode(@Param("code") String code);

    @Select("SELECT COUNT(*) > 0 FROM sys_role WHERE code = #{code} AND id <> #{excludeId}")
    boolean existsByCodeExcluding(@Param("code") String code, @Param("excludeId") Long excludeId);

    @Select("SELECT r.id FROM sys_role r JOIN sys_user_role ur ON ur.role_id = r.id "
            + "WHERE ur.user_id = #{userId} ORDER BY r.id")
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);

    @Select("SELECT r.name FROM sys_role r JOIN sys_user_role ur ON ur.role_id = r.id "
            + "WHERE ur.user_id = #{userId} ORDER BY r.id")
    List<String> selectRoleNamesByUserId(@Param("userId") Long userId);
}
