package com.system.dto.Goods;

import lombok.Data;

import java.util.List;

@Data
public class GoodsFilterDTO {
    private String goodsName;
    private String goodsAttribute;
    private String goodsStatus;
    private String remark;
    private List<String> tags;
    private String tagOperator = "OR";
    private Boolean includeAllTags;
}
