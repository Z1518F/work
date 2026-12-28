package com.campus.venue.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class AssignRolesDTO {

    @NotEmpty(message = "请至少选择一个角色")
    private List<Long> roleIds;
}
