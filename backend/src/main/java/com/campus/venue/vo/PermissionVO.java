package com.campus.venue.vo;

import com.campus.venue.entity.SysPermission;
import lombok.Data;

@Data
public class PermissionVO {

    private Long id;
    private String code;
    private String name;
    private String module;
    private String description;

    public static PermissionVO from(SysPermission p) {
        PermissionVO vo = new PermissionVO();
        vo.setId(p.getId());
        vo.setCode(p.getCode());
        vo.setName(p.getName());
        vo.setModule(p.getModule());
        vo.setDescription(p.getDescription());
        return vo;
    }
}
