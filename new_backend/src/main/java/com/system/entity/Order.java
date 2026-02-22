package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("`order`")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNumber;
    private Long customId;
    private Long goodsId;
    private BigDecimal totalAmount;//总金额
    private Integer orderStatus;//状态
    private String paymentMethod;//支付方式
    private Date paymentTime;//支付时间
    private String shippingAddress;//收获地址
    private String contactPhone;//联系电话
    private String recipientName;//收货人名称
    private String orderRemark;//备注
    private Date createTime;
    private Date updateTime;
}
