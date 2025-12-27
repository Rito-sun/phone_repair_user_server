package com.phonerepair.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;


@Data
public class ForgetPasswordDTO {

    private String email;

    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, message = "新密码至少6个字符")
    private String newPassword;

    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, message = "新密码至少6个字符")
    private String confirmPassword;
}
