package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("goods")
public class Goods {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String goodsName;
    private BigDecimal goodsPrice;
    private String goodsAttribute;
    private String goodsStatus;
    private Integer stockQuantity;
    private String imageUrl;
    private Date createTime;
    private Date updateTime;
    private String remark;
    private Long costomId;
    @TableField(exist = false)
    private List<String> tags; // 标签列表（非数据库字段）
}
