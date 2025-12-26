package com.phonerepair.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class RepairRequestDTO {
    @NotNull(message = "手机型号不能为空")
    private Integer modelId;

    @NotNull(message = "故障类型不能为空")
    @Size(min = 1, message = "至少选择一个故障类型")
    private List<Integer> faultIds;

    private String faultDescription;

    @NotNull(message = "服务方式不能为空")
    private Integer serviceType; // 1-上门维修, 2-到店维修

    @NotBlank(message = "联系人不能为空")
    @Size(min = 2, max = 50, message = "联系人姓名长度在2-50个字符之间")
    private String contactPerson;

    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;

    private String province;
    private String city;
    private String district;

    @NotBlank(message = "详细地址不能为空")
    private String address;

    private String floor;
    private String notes;
}