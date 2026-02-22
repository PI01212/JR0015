package com.system.vo.Goods;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class GoodsVO
{
    private Long id;
    private String goodsName;
    private BigDecimal goodsPrice;
    private String goodsAttribute;
    private String goodsStatus;
    private Long categoryId;
    private Integer stockQuantity;
    private String imageUrl;
    private String remark;
    private Long costomId;
    private String costomName;
    private String avatar;
    private List<String> tags;

}
