package com.campus.venue.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class AssignPermsDTO {

    @NotNull(message = "权限列表不能为空")
    private List<Long> permissionIds;
}
