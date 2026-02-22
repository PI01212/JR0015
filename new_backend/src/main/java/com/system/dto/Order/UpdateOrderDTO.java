package com.system.dto.Order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class UpdateOrderDTO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNumber;
    private Integer orderStatus;//状态
    private String paymentMethod;//支付方式
    private Date paymentTime;//支付时间
    private String shippingAddress;//收获地址
    private String contactPhone;//联系电话
    private String recipientName;//收货人名称
    private String orderRemark;//备注
}
