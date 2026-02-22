package com.system.dto.Goods;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;


@Data
public class UpdateGoodsDTO {
    private Long id;
    private String goodsName;
    private BigDecimal goodsPrice;
    private String goodsAttribute;
    private String goodsStatus;
    private Integer stockQuantity;
    private String imageUrl;
    private String remark;
    private Long costomId;
    private List<String> tags;
}
