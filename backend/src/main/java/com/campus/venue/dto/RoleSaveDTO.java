package com.campus.venue.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RoleSaveDTO {

    @NotBlank(message = "角色编码不能为空")
    @Pattern(regexp = "^[A-Za-z][A-Za-z0-9_]{1,31}$",
            message = "角色编码须以字母开头，由 2 到 32 位字母、数字或下划线组成")
    private String code;

    @NotBlank(message = "角色名称不能为空")
    @Size(max = 32, message = "角色名称不能超过 32 个字符")
    private String name;

    @Size(max = 255, message = "角色描述不能超过 255 个字符")
    private String description;

    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status;
}
