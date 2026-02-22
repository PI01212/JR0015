package com.system.dto.Goods;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AddGoodsDTO {
    private String goodsName;
    private BigDecimal goodsPrice;
    private Long costomId;
    private String goodsAttribute;
    private String goodsStatus;
    private Integer stockQuantity;
    private String imageUrl;
    private String remark;
    private List<String> tags; // 新增标签字段
}
