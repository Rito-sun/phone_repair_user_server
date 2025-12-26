// PhoneBrand.java
package com.phonerepair.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("phone_brand")
public class PhoneBrand {
    @TableId(type = IdType.AUTO)
    private Integer brandId;
    private String brandName;
    private String logoUrl;
    private LocalDateTime createdAt;
}