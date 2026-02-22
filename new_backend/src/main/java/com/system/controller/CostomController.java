package com.system.controller;

import com.system.dto.Costom.CostomLoginDTO;
import com.system.dto.Costom.CostomRegisterDTO;
import com.system.dto.Costom.IdNameDTO;
import com.system.dto.User.UserChangePwdDTO;
import com.system.dto.User.UserUpdateDTO;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.CostomService;
import com.system.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/costom")
@Validated
public class CostomController {
    @Autowired
    private CostomService costomService;
    //注册
    @PostMapping("/register")
    public ResponseResult register(@RequestBody CostomRegisterDTO request) {
        return costomService.register(request.getUsername(), request.getAccount(), request.getPassword());
    }

    //登陆
    @PostMapping("/login")
    public ResponseResult login(@RequestBody CostomLoginDTO request) {
        return costomService.login(request);
    }
    @GetMapping("/getIdandName")
    public ResponseResult getIdandName(@RequestHeader("Authorization") String authHeader){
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
            return costomService.getIdandName();
        } catch (Exception e) {
            log.error("获取订单列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    //更新用户信息
    @PostMapping("/updateInfo")
    public ResponseResult update(@RequestHeader("Authorization") String authHeader, @RequestBody UserUpdateDTO request) {
        // 解析 Token，获取 UserId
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
            //合法就给service层处理
            request.setId(Long.parseLong(userId));
            return costomService.updateInfo(request);
        } catch (Exception e) {
            log.error("出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    //修改密码
    @PostMapping("/changePassword")
    public ResponseResult changePassword(@RequestHeader("Authorization") String authHeader, @RequestBody @Valid UserChangePwdDTO request) {
// 解析 Token，获取 UserId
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
            //合法就给service层处理
            request.setId(Long.parseLong(userId));
            return costomService.changePassword(request);
        } catch (Exception e) {
            log.error("出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
}
