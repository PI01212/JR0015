package com.system.controller;

import com.system.dto.Article.ArticleListDTO;
import com.system.dto.CarProduct.UpdateProductDTO;
import com.system.dto.Goods.AddGoodsDTO;
import com.system.dto.Order.AddOrderDTO;
import com.system.dto.Order.OrderListDTO;
import com.system.dto.Order.UpdateOrderDTO;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.OrderService;
import com.system.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/order")
@Validated
public class OrderController {
    @Autowired
    private OrderService orderService;
    @PostMapping("/getOrderList")
    public ResponseResult getOrderList(@RequestHeader("Authorization") String authHeader, @RequestBody OrderListDTO orderListDTO) {
//校验token看看是否有权限
        String token = authHeader.replace("Bearer ", "");
        Claims claims = null; // 解析 Token
        try {
            claims = JwtUtil.parseJWT(token);
            String userId = claims.getSubject(); // 获取 UserId (subject 存的 userId)
            //判断是否合法
            if (userId == null) {
                //无权限
                return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
            }
            return orderService.getOrderList(orderListDTO);
        } catch (Exception e) {
            log.error("获取订单列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    @PatchMapping("/updateOrder")
    public ResponseResult updateOrder(@RequestHeader("Authorization") String authHeader, @RequestBody UpdateOrderDTO updateOrderDTO) {
//校验token看看是否有权限
        String token = authHeader.replace("Bearer ", "");
        Claims claims = null; // 解析 Token
        try {
            claims = JwtUtil.parseJWT(token);
            String userId = claims.getSubject(); // 获取 UserId (subject 存的 userId)
            //判断是否合法
            if (userId == null) {
                //无权限
                return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
            }
            return orderService.updateOrder(updateOrderDTO);
        } catch (Exception e) {
            log.error("获取订单列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    @DeleteMapping("/deleteOrder")
    public ResponseResult deleteOrder(@RequestHeader("Authorization") String authHeader, @RequestParam("id") Long id) {
        //校验token看看是否有权限
        String token = authHeader.replace("Bearer ", "");
        Claims claims = null; // 解析 Token
        try {
            claims = JwtUtil.parseJWT(token);
            String userId = claims.getSubject(); // 获取 UserId (subject 存的 userId)
            //判断是否合法
            if (userId == null) {
                //无权限
                return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
            }
            return orderService.deleteOrder(id);
        } catch (Exception e) {
            log.error("出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    @PostMapping("/addOrder")
    public ResponseResult addOrder(@RequestHeader("Authorization") String authHeader, @RequestBody AddOrderDTO addOrderDTO) {
        // 校验token看看是否有权限
        String token = authHeader.replace("Bearer ", "");
        Claims claims = null; // 解析 Token
        try {
            claims = JwtUtil.parseJWT(token);
            String userId = claims.getSubject(); // 获取 UserId (subject 存的 userId)
            // 判断是否合法
            if (userId == null) {
                // 无权限
                return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
            }
            return orderService.addOrder(addOrderDTO);
        } catch (Exception e) {
            log.error("添加商品出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

}
