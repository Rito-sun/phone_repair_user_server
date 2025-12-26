// RepairRequestLog.java
package com.phonerepair.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("repair_request_log")
public class RepairRequestLog {
    @TableId(type = IdType.AUTO)
    private Integer logId;
    private Integer requestId;
    private String oldStatus;
    private String newStatus;
    private Integer operatorId;
    private String operatorType;
    private String notes;
    private LocalDateTime createdAt;
}