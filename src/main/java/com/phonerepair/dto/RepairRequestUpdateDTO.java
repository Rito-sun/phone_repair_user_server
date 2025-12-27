// RepairRequestUpdateDTO.java
package com.phonerepair.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
public class RepairRequestUpdateDTO {
    @NotNull(message = "服务方式不能为空")
    private Integer serviceType;  // 1:上门维修, 2:到店维修

    @NotBlank(message = "联系人不能为空")
    private String contactPerson;

    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;

    @NotNull(message = "省份不能为空")
    private String province;

    @NotNull(message = "城市不能为空")
    private String city;

    @NotNull(message = "区县不能为空")
    private String district;

    @NotBlank(message = "详细地址不能为空")
    private String address;

    private String floor;  // 楼层/门牌号（可选）

    private String notes;  // 备注（可选）

    @NotNull(message = "故障类型不能为空")
    private List<Integer> faultIds;  // 故障类型ID列表

    private String appointmentTime;  // 预约时间（可选）
}