package com.campus.venue.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class UserCreateDTO {

    @NotBlank(message = "用户名不能为空")
    @Pattern(regexp = "^[A-Za-z0-9]{4,20}$", message = "用户名必须为 4 到 20 位字母或数字")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&._-]{8,32}$",
            message = "密码长度须为 8 到 32 位，且同时包含字母和数字")
    private String password;

    @Size(max = 32, message = "姓名长度不能超过 32 个字符")
    private String realName;

    @Email(message = "邮箱格式不正确")
    @Size(max = 64, message = "邮箱长度不能超过 64 个字符")
    private String email;

    @Size(max = 20, message = "联系电话不能超过 20 个字符")
    private String phone;

    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status;

    @NotEmpty(message = "请至少选择一个角色")
    private List<Long> roleIds;
}
