package com.system.dto.Goods;

import lombok.Data;

@Data
public class GoodsListDTO {
    private Integer pageNum;  // 当前页码
    private Integer pageSize;     // 每页数量
    private GoodsFilterDTO filterForm; // 查询条件
}
