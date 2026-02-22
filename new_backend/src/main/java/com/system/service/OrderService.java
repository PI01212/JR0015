package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.Order.AddOrderDTO;
import com.system.dto.Order.OrderListDTO;
import com.system.dto.Order.UpdateOrderDTO;
import com.system.entity.Order;
import com.system.entity.ResponseResult;

public interface OrderService extends IService<Order> {
    ResponseResult getOrderList(OrderListDTO orderListDTO);

    ResponseResult updateOrder(UpdateOrderDTO updateOrderDTO);

    ResponseResult deleteOrder(Long id);

    ResponseResult addOrder(AddOrderDTO addOrderDTO);
}
