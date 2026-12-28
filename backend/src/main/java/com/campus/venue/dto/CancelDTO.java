package com.campus.venue.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CancelDTO {

    @Size(max = 255, message = "取消原因不能超过 255 个字符")
    private String remark;
}
