package com.system.dto.Order;

import com.system.dto.Goods.GoodsFilterDTO;
import lombok.Data;

@Data
public class OrderListDTO {
    private Integer pageNum;  // 当前页码
    private Integer pageSize;     // 每页数量
    private OrderFilterDTO filterForm; // 查询条件
}
