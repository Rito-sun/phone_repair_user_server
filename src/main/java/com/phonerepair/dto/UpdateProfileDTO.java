// UpdateProfileDTO.java
package com.phonerepair.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class UpdateProfileDTO {
    @NotBlank(message = "用户名不能为空")
    @Length(min = 2, max = 20, message = "用户名长度在2-20个字符之间")
    private String userName;

    private String userGender;

    @Pattern(regexp = "^1[3-9]\\d{9}$|^$", message = "手机号格式不正确")
    private String userPhone;

    private String userBio;

    private String birthday; // YYYY-MM-DD格式
}