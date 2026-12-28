package com.campus.venue.vo;

import com.campus.venue.entity.VenueCategory;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VenueCategoryVO {

    private Long id;
    private String name;
    private String code;
    private Integer sort;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static VenueCategoryVO from(VenueCategory category) {
        VenueCategoryVO vo = new VenueCategoryVO();
        vo.setId(category.getId());
        vo.setName(category.getName());
        vo.setCode(category.getCode());
        vo.setSort(category.getSort());
        vo.setCreatedAt(category.getCreatedAt());
        vo.setUpdatedAt(category.getUpdatedAt());
        return vo;
    }
}
