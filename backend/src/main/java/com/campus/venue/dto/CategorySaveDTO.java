package com.campus.venue.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategorySaveDTO {

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 32, message = "分类名称不能超过 32 个字符")
    private String name;

    @NotBlank(message = "分类编码不能为空")
    @Pattern(regexp = "^[a-z][a-z0-9_]{1,31}$", message = "分类编码须以小写字母开头，由 2 到 32 位小写字母、数字或下划线组成")
    private String code;

    @Min(value = 0, message = "排序值不能为负数")
    private Integer sort;
}
