package com.phonerepair.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

/**
 * 屏幕维修预约实体类
 */

@TableName(value = "screen_repair_appointments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScreenRepairAppointment {

    private Integer id;

    // 客户基本信息
    @TableField("customer_name")
    private String customerName;

    @TableField("phone_number")
    private String phoneNumber;

    // 手机信息
    @TableField("phone_brand")
    private String phoneBrand;

    @TableField("phone_model")
    private String phoneModel;

    @TableField("screen_type")
    private String screenType;

    // 故障描述
    @TableField("problem_description")
    private String problemDescription;

    // 预约信息
    @TableField("appointment_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm") // 指定前端发送的时间格式
    private LocalDateTime appointmentTime;

    @TableField("service_type")
    private String serviceType;

    @TableField("service_address")
    private String serviceAddress;


    // 备注信息
    @TableField("remark")
    private String remark;

    // 创建和更新时间
    @TableField("created_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm") // 指定前端发送的时间格式
    private LocalDateTime createdAt;

    @TableField("updated_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm") // 指定前端发送的时间格式
    private LocalDateTime updatedAt;

}