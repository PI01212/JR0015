package com.system.controller;

import com.system.dto.Article.ArticleListDTO;
import com.system.dto.Goods.AddGoodsDTO;
import com.system.dto.Goods.GoodsListDTO;
import com.system.dto.Goods.UpdateGoodsDTO;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.GoodsService;
import com.system.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/goods")
@Validated
public class GoodsController {
    @Autowired
    private GoodsService goodsService;

    @PostMapping("/getGoodsList")
    public ResponseResult getGoodsList(@RequestHeader("Authorization") String authHeader, @RequestBody GoodsListDTO goodsListDTO) {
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
            return goodsService.getGoodsList(goodsListDTO);
        } catch (Exception e) {
            log.error("获取商品列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @GetMapping("/getAllGoods")
    public ResponseResult getAllGoods(@RequestHeader("Authorization") String authHeader) {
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
            return goodsService.getAllGoods();
        } catch (Exception e) {
            log.error("获取商品列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @PostMapping("/addGoods")
    public ResponseResult addGoods(@RequestHeader("Authorization") String authHeader, @RequestBody AddGoodsDTO addGoodsDTO) {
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
            return goodsService.addGoods(addGoodsDTO);
        } catch (Exception e) {
            log.error("添加商品出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @PatchMapping("/updateGoods")
    public ResponseResult updateGoods(@RequestHeader("Authorization") String authHeader, @RequestBody UpdateGoodsDTO updateGoodsDTO) {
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
            return goodsService.updateGoods(updateGoodsDTO);
        } catch (Exception e) {
            log.error("更新商品出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @DeleteMapping("/deleteGoods")
    public ResponseResult deleteGoods(@RequestHeader("Authorization") String authHeader, @RequestParam("id") Long id) {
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
            return goodsService.deleteGoods(id);
        } catch (Exception e) {
            log.error("删除商品出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 根据标签查询商品
     * @param tags 标签列表
     * @param operator 操作符：AND/OR，默认为OR
     * @param pageNum 页码
     * @param pageSize 每页大小
     */
    @GetMapping("/byTags")
    public ResponseResult getGoodsByTags(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam List<String> tags,
            @RequestParam(required = false, defaultValue = "OR") String operator,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {

        // 校验token
        String token = authHeader.replace("Bearer ", "");
        Claims claims = null;
        try {
            claims = JwtUtil.parseJWT(token);
            String userId = claims.getSubject();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
            }
            return goodsService.getGoodsByTags(tags, operator, pageNum, pageSize);
        } catch (Exception e) {
            log.error("根据标签查询商品出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 获取商品的标签
     */
    @GetMapping("/{goodsId}/tags")
    public ResponseResult getGoodsTags(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long goodsId) {

        // 校验token
        String token = authHeader.replace("Bearer ", "");
        Claims claims = null;
        try {
            claims = JwtUtil.parseJWT(token);
            String userId = claims.getSubject();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
            }
            return goodsService.getGoodsTags(goodsId);
        } catch (Exception e) {
            log.error("获取商品标签出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 批量更新商品标签
     */
    @PostMapping("/batchUpdateTags")
    public ResponseResult batchUpdateTags(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<Long, List<String>> goodsTagsMap) {

        // 校验token
        String token = authHeader.replace("Bearer ", "");
        Claims claims = null;
        try {
            claims = JwtUtil.parseJWT(token);
            String userId = claims.getSubject();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
            }
            return goodsService.batchUpdateTags(goodsTagsMap);
        } catch (Exception e) {
            log.error("批量更新商品标签出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 获取所有标签
     */
    @GetMapping("/tags/all")
    public ResponseResult getAllTags(@RequestHeader("Authorization") String authHeader) {
        // 校验token
        String token = authHeader.replace("Bearer ", "");
        Claims claims = null;
        try {
            claims = JwtUtil.parseJWT(token);
            String userId = claims.getSubject();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
            }
            return goodsService.getAllTags();
        } catch (Exception e) {
            log.error("获取所有标签出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 获取热门标签
     */
    @GetMapping("/tags/hot")
    public ResponseResult getHotTags(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {

        String token = authHeader.replace("Bearer ", "");
        Claims claims = null;
        try {
            claims = JwtUtil.parseJWT(token);
            String userId = claims.getSubject();
            if (userId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
            }
            return goodsService.getHotTags(limit);
        } catch (Exception e) {
            log.error("获取热门标签出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    @GetMapping("/getGoodsDetail/{goodsId}")
    public ResponseResult getGoodsDetail(@RequestHeader("Authorization") String authHeader, @PathVariable Long goodsId) {
        // 校验token看看是否有权限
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
            return goodsService.getGoodsDetail(goodsId);
        } catch (Exception e) {
            log.error("获取商品详情出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
}