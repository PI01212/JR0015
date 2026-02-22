package com.system.dto.Order;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class AddOrderDTO {
    private Long id;
    private String orderNumber;
    private Long customId;
    private Long goodsId;
    private BigDecimal totalAmount;//总金额
    private String paymentMethod;//支付方式
    private Date paymentTime;//支付时间
    private String shippingAddress;//收获地址
    private String contactPhone;//联系电话
    private String recipientName;//收货人名称
    private String orderRemark;//备注
}
