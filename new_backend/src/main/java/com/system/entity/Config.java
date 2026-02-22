package com.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import org.codehaus.jettison.json.JSONObject;


@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("config")
public class Config {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("imageURL")
    private String imageURL;

    private String description;
    private String href;

    @TableField("carId")
    private Long carId;

    private Integer status;
    private String type;

    @TableField("carName")
    private String carName;
    // 使用 FastJson 的 JSONObject，MyBatis-Plus 有内置的类型处理器
//    @TableField(value = "sales_data", typeHandler = com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler.class)
//    private JSONObject salesData = new JSONObject();
    @TableField("sales_data")
    private String salesData = "{}";

}