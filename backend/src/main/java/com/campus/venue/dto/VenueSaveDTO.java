package com.campus.venue.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class VenueSaveDTO {

    @NotNull(message = "所属分类不能为空")
    private Long categoryId;

    @NotBlank(message = "场地名称不能为空")
    @Size(max = 64, message = "场地名称不能超过 64 个字符")
    private String name;

    @NotBlank(message = "场地编号不能为空")
    @Size(max = 32, message = "场地编号不能超过 32 个字符")
    private String code;

    @NotNull(message = "容纳人数不能为空")
    @Min(value = 1, message = "容纳人数必须大于 0")
    @Max(value = 100000, message = "容纳人数超出合理范围")
    private Integer capacity;

    @NotBlank(message = "场地位置不能为空")
    @Size(max = 128, message = "场地位置不能超过 128 个字符")
    private String location;

    @Size(max = 500, message = "场地说明不能超过 500 个字符")
    private String description;

    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status;
}
