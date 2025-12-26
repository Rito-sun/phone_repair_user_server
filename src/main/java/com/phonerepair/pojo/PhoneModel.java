// PhoneModel.java
package com.phonerepair.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("phone_model")
public class PhoneModel {
    @TableId(type = IdType.AUTO)
    private Integer modelId;
    private Integer brandId;
    private String modelName;
    private String imageUrl;
    private String description;
    private LocalDateTime createdAt;


}