package com.phonerepair.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterDTO {


    @NotBlank(message = "姓名不能为空")
    private String userName;

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String userEmail;

    @NotBlank(message = "密码不能为空")
    private String userPassword;

    @NotBlank(message = "手机号不能为空")
    private String userPhone;
}
