// RepairRequest.java
package com.phonerepair.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("repair_request")
public class RepairRequest {
    @TableId(type = IdType.AUTO)
    private Integer requestId;
    private String requestNo;
    private Integer userId;
    private Integer modelId;
    private String faultIds;
    private String faultDescription;
    private Integer serviceType;
    private String contactPerson;
    private String contactPhone;
    private String province;
    private String city;
    private String district;
    private String address;
    private String floor;
    private String notes;
    private String requestStatus;
    private BigDecimal estimatedPrice;
    private BigDecimal actualPrice;
    private LocalDateTime appointmentTime;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}