package com.campus.venue.vo;

import com.campus.venue.entity.Venue;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VenueVO {

    private Long id;
    private Long categoryId;
    private String categoryName;
    private String name;
    private String code;
    private Integer capacity;
    private String location;
    private String description;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static VenueVO from(Venue venue) {
        VenueVO vo = new VenueVO();
        vo.setId(venue.getId());
        vo.setCategoryId(venue.getCategoryId());
        vo.setName(venue.getName());
        vo.setCode(venue.getCode());
        vo.setCapacity(venue.getCapacity());
        vo.setLocation(venue.getLocation());
        vo.setDescription(venue.getDescription());
        vo.setStatus(venue.getStatus());
        vo.setCreatedAt(venue.getCreatedAt());
        vo.setUpdatedAt(venue.getUpdatedAt());
        return vo;
    }
}
