package com.phonerepair.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {

    @TableId(value = "user_id", type = IdType.AUTO)
    private Integer userId;

    private String userName;     // MP会自动转换为下划线 user_name
    private String userEmail;    // user_email
    private String userPassword; // user_password
    private String userPhone;    // user_phone

    // 性别字段建议使用枚举转换器
    // 使用枚举，配合枚举转换器
    @TableField("user_gender")
    private String userGender;
    private String userBio;      // user_bio

    private String avatar;       // 直接对应 avatar

    private LocalDateTime birthday;  // 生日，LocalDate对应DATE

    private Boolean isActive;    // is_active

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;


    // 性别枚举
    public enum Gender {
        MALE("male", "男"),
        FEMALE("female", "女"),
        SECRET("secret", "保密");

        private final String code;
        private final String description;

        Gender(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        public static Gender fromCode(String code) {
            for (Gender gender : values()) {
                if (gender.code.equals(code)) {
                    return gender;
                }
            }
            return SECRET;
        }
    }
}