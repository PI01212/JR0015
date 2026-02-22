package com.system.dto.config;

import com.system.dto.CarProduct.ProductFilterDTO;
import lombok.Data;

@Data
public class ConfigListDTO {
    private Integer pageNum;  // 当前页码
    private Integer pageSize;     // 每页数量
    private ConfigFilterDTO filterForm; // 查询条件
}
