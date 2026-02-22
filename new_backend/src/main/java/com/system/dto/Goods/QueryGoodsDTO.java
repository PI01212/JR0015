package com.system.dto.Goods;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

// 查询商品DTO
@Data
public class QueryGoodsDTO {
    private String goodsName;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String goodsStatus;
    private List<String> tags; // 查询标签
    private String tagOperator = "OR"; // 标签操作符：AND/OR
    private Integer page = 1;
    private Integer size = 10;
}