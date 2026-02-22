package com.system.vo.Order;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class OrderVO {
    private Long id;
    private String orderNumber;
    private Long customId;
    private String customName;

    // 通用商品字段
    private Long goodsId;           // 商品ID（可以是Goods或CarProduct的ID）
    private String goodsType;       // 商品类型：goods/car_product
    private String goodsName;       // 商品名称
    private BigDecimal goodsPrice;  // 商品价格
    private String imageUrl;        // 商品图片

    private BigDecimal totalAmount;     // 总金额
    private Integer orderStatus;        // 状态
    private String paymentMethod;       // 支付方式
    private Date paymentTime;           // 支付时间
    private String shippingAddress;     // 收获地址
    private String contactPhone;        // 联系电话
    private String recipientName;       // 收货人名称
    private String orderRemark;         // 备注
    private Date createTime;
    private Date updateTime;
}