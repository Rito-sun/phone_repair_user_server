// FaultType.java
package com.phonerepair.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("fault_type")
public class FaultType {
    @TableId(type = IdType.AUTO)
    private Integer faultId;
    private String faultName;
    private String faultIcon;
    private String description;
    private BigDecimal estimatedPriceMin;
    private BigDecimal estimatedPriceMax;
    private LocalDateTime createdAt;
}