package com.phonerepair.vo;

import com.phonerepair.pojo.FaultType;
import com.phonerepair.pojo.PhoneModel;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class RepairRequestVO {
    private Integer requestId;
    private String requestNo;
    private Integer userId;
    private PhoneModel phoneModel;
    private List<FaultType> faults;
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