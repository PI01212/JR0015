package com.system.dto.Order;

import lombok.Data;

@Data
public class OrderFilterDTO {
    private String orderNumber;
    private Integer orderStatus;//状态
    private String contactPhone;//联系电话
}
