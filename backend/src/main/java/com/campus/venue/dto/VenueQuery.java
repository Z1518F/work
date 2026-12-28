package com.campus.venue.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class VenueQuery {

    @Min(value = 1, message = "页码最小为 1")
    private long page = 1;

    @Min(value = 1, message = "每页条数最小为 1")
    @Max(value = 100, message = "每页条数不能超过 100")
    private long size = 10;

    private Long categoryId;

    private String keyword;

    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status;

    @Min(value = 0, message = "最小容纳人数不能为负数")
    private Integer minCapacity;
}
