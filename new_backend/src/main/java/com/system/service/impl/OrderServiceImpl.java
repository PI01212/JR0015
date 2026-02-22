package com.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.Order.AddOrderDTO;
import com.system.dto.Order.OrderFilterDTO;
import com.system.dto.Order.OrderListDTO;
import com.system.dto.Order.UpdateOrderDTO;
import com.system.entity.*;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.OrderMapper;
import com.system.service.CarProductService;
import com.system.service.CostomService;
import com.system.service.GoodsService;
import com.system.service.OrderService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.Order.OrderVO;
import com.system.vo.PageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Random;


@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
    @Autowired
    private CostomService costomService;
    @Autowired
    private CarProductService carProductService;
    @Autowired
    private GoodsService goodsService;

        @Override
        public ResponseResult getOrderList(OrderListDTO orderListDTO) {
            Integer currentPage = orderListDTO.getPageNum() != null ? orderListDTO.getPageNum() : 1;
            Integer pageSize = orderListDTO.getPageSize() != null ? orderListDTO.getPageSize() : 10;

            OrderFilterDTO filter = orderListDTO.getFilterForm();
            Page<Order> page = new Page<>(currentPage, pageSize);

            // 构建查询条件
            LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();

            if (filter != null) {
                if (filter.getOrderNumber() != null && !filter.getOrderNumber().trim().isEmpty()) {
                    queryWrapper.like(Order::getOrderNumber, filter.getOrderNumber().trim());
                }
                if (filter.getContactPhone() != null && !filter.getContactPhone().trim().isEmpty()) {
                    queryWrapper.like(Order::getContactPhone, filter.getContactPhone().trim());
                }
                if (filter.getOrderStatus() != null) {
                    queryWrapper.eq(Order::getOrderStatus, filter.getOrderStatus());
                }
            }

            queryWrapper.orderByAsc(Order::getId);
            page(page, queryWrapper);

            // 获取数据并填充商品信息
            List<Order> orderList = page.getRecords();
            List<OrderVO> voList = fillGoodsInfo(orderList);

            PageVo pageVo = new PageVo(voList, page.getTotal());
            return ResponseResult.okResult(pageVo);
        }

    @Override
    public ResponseResult updateOrder(UpdateOrderDTO updateOrderDTO) {
        Order order = BeanCopyUtils.copyBean(updateOrderDTO, Order.class);
        Date now = new Date();
        updateById(order);
        order.setUpdateTime(now);
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult deleteOrder(Long id) {
        try {
            // 参数校验
            if (id == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "订单ID不能为空");
            }

            Order existingOrder = this.getById(id);
            if (existingOrder == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "订单不存在");
            }

            if (!(existingOrder.getOrderStatus()==3||existingOrder.getOrderStatus()==4)) {
                return ResponseResult.errorResult(AppHttpCodeEnum.OPERATION_NOT_ALLOWED,
                        String.format("订单【%s】还未签收或取消，无法删除。", existingOrder.getOrderNumber()));
            }

            // 删除商品
            boolean deleteResult = this.removeById(id);
            if (!deleteResult) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "订单删除失败");
            }

            return ResponseResult.okResult("订单删除成功");

        } catch (Exception e) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "系统异常，删除订单失败");
        }
    }

    @Override
    public ResponseResult addOrder(AddOrderDTO addOrderDTO) {
        Order newOrder = BeanCopyUtils.copyBean(addOrderDTO, Order.class);
        Date now = new Date();

        // 生成订单号：格式为 ORD + 年月日时分秒毫秒 + 随机数
        String orderNumber = generateOrderNumber();
        newOrder.setOrderNumber(orderNumber);

        newOrder.setCreateTime(now);
        newOrder.setUpdateTime(now);
        newOrder.setOrderStatus(1);
        newOrder.setPaymentTime(now);
        save(newOrder);

        return ResponseResult.okResult();
    }
    /**
     * 生成订单号
     * 格式: ORD + yyyyMMddHHmmssSSS + 随机3位数字
     */
    private String generateOrderNumber() {
        // 格式: ORD20231215143045258 + 随机3位
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
        String timeStr = sdf.format(new Date());

        // 生成3位随机数，保证同一毫秒内不重复
        Random random = new Random();
        int randomNum = random.nextInt(900) + 100; // 100-999

        return "ORD" + timeStr + randomNum;
    }
    /**
         * 填充商品信息 - 通过尝试查询两种表
         */
        private List<OrderVO> fillGoodsInfo(List<Order> orderList) {
            List<OrderVO> voList = BeanCopyUtils.copyBeanList(orderList, OrderVO.class);

            for (int i = 0; i < orderList.size(); i++) {
                Order order = orderList.get(i);
                OrderVO orderVO = voList.get(i);

                // 填充商品信息
                fillGoodsDetails(order, orderVO);

                // 填充客户信息
                fillCustomInfo(order, orderVO);
            }

            return voList;
        }

        /**
         * 填充商品详细信息 - 尝试查询两种商品表
         */
        private void fillGoodsDetails(Order order, OrderVO orderVO) {
            if (order.getGoodsId() == null) {
                return;
            }

            // 先尝试查询 Goods 表
            Goods goods = goodsService.getById(order.getGoodsId());
            if (goods != null) {
                orderVO.setGoodsName(goods.getGoodsName());
                orderVO.setGoodsPrice(goods.getGoodsPrice());
                orderVO.setImageUrl(goods.getImageUrl());
                orderVO.setGoodsType("goods"); // 设置商品类型
                return;
            }

            // 如果 Goods 表中没有，再查询 CarProduct 表
            CarProduct carProduct = carProductService.getById(order.getGoodsId());
            if (carProduct != null) {
                orderVO.setGoodsName(carProduct.getBrand() + " " + carProduct.getModel());
                orderVO.setGoodsPrice(carProduct.getPrice());
                orderVO.setImageUrl(carProduct.getImageUrl());
                orderVO.setGoodsType("car_product"); // 设置商品类型
            }
        }

        /**
         * 填充客户信息
         */
        private void fillCustomInfo(Order order, OrderVO orderVO) {
            if (order.getCustomId() != null) {
                Costom custom = costomService.getById(order.getCustomId());
                if (custom != null) {
                    orderVO.setCustomName(custom.getAccount());
                }
            }
        }
}
