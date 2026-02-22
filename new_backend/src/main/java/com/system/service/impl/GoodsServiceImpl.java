package com.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.Goods.AddGoodsDTO;
import com.system.dto.Goods.GoodsFilterDTO;
import com.system.dto.Goods.GoodsListDTO;
import com.system.dto.Goods.UpdateGoodsDTO;
import com.system.entity.Goods;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.GoodsMapper;
import com.system.service.CostomService;
import com.system.service.GoodsService;
import com.system.utils.BeanCopyUtils;
import com.system.utils.RedisCache;
import com.system.vo.Goods.GoodsVO;
import com.system.vo.PageVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * 商品服务实现类
 */
@Slf4j
@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private CostomService costomService;

    @Autowired
    private RedisCache redisCache;

    /**
     * 获取商品列表（带分页和筛选）
     */
    @Override
    public ResponseResult getGoodsList(GoodsListDTO goodsListDTO) {
        try {
            Integer currentPage = goodsListDTO.getPageNum() != null ? goodsListDTO.getPageNum() : 1;
            Integer pageSize = goodsListDTO.getPageSize() != null ? goodsListDTO.getPageSize() : 10;

            com.baomidou.mybatisplus.extension.plugins.pagination.Page<Goods> page =
                    new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(currentPage, pageSize);

            LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();

            // 筛选条件
            GoodsFilterDTO filter = goodsListDTO.getFilterForm();
            if (filter != null) {
                // 商品名称筛选
                if (filter.getGoodsName() != null && !filter.getGoodsName().trim().isEmpty()) {
                    queryWrapper.like(Goods::getGoodsName, filter.getGoodsName().trim());
                }

                // 商品属性筛选
                if (filter.getGoodsAttribute() != null && !filter.getGoodsAttribute().trim().isEmpty()) {
                    queryWrapper.like(Goods::getGoodsAttribute, filter.getGoodsAttribute().trim());
                }

                // 商品状态筛选
                if (filter.getGoodsStatus() != null && !filter.getGoodsStatus().trim().isEmpty()) {
                    queryWrapper.eq(Goods::getGoodsStatus, filter.getGoodsStatus().trim());
                }

                // 标注筛选
                if (filter.getRemark() != null && !filter.getRemark().trim().isEmpty()) {
                    queryWrapper.like(Goods::getRemark, filter.getRemark().trim());
                }

                // 标签筛选
                if (filter.getTags() != null && !filter.getTags().isEmpty()) {
                    Set<Long> goodsIds = redisCache.getGoodsIdsByTags(
                            filter.getTags(),
                            filter.getTagOperator() != null ? filter.getTagOperator() : "OR"
                    );

                    if (goodsIds != null && !goodsIds.isEmpty()) {
                        queryWrapper.in(Goods::getId, goodsIds);
                    } else {
                        // 如果没有匹配的标签，返回空结果
                        return ResponseResult.okResult(new PageVo(Collections.emptyList(), 0L));
                    }
                }
            }

            // 默认按创建时间倒序排序
            queryWrapper.orderByDesc(Goods::getCreateTime);

            // 分页查询
            page(page, queryWrapper);

            // 转换为VO列表
            List<GoodsVO> voList = convertGoodsToVO(page.getRecords());

            // 返回分页结果
            PageVo pageVo = new PageVo(voList, page.getTotal());
            return ResponseResult.okResult(pageVo);

        } catch (Exception e) {
            log.error("获取商品列表失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "获取商品列表失败");
        }
    }

    /**
     * 获取所有商品（不分页）
     */
    @Override
    public ResponseResult getAllGoods() {
        try {
            // 查询所有商品
            LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByDesc(Goods::getCreateTime);
            List<Goods> goodsList = list(queryWrapper);

            // 转换为VO列表
            List<GoodsVO> voList = convertGoodsToVO(goodsList);

            return ResponseResult.okResult(voList);

        } catch (Exception e) {
            log.error("获取所有商品失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "获取所有商品失败");
        }
    }

    /**
     * 根据ID获取商品详情
     */
    @Override
    public ResponseResult getGoodsDetail(Long goodsId) {
        try {
            if (goodsId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "商品ID不能为空");
            }

            // 查询商品基本信息
            Goods goods = getById(goodsId);
            if (goods == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.valueOf("商品不存在"));
            }

            // 转换为VO
            GoodsVO goodsVO = BeanCopyUtils.copyBean(goods, GoodsVO.class);

            // 获取卖家信息
            if (goods.getCostomId() != null) {
                try {
                    String costomName = costomService.getUserName(goods.getCostomId());
                    String avatar = costomService.getAvatar(goods.getCostomId());
                    goodsVO.setCostomName(costomName);
                    goodsVO.setAvatar(avatar);
                } catch (Exception e) {
                    log.warn("获取卖家信息失败，商品ID：{}", goodsId, e);
                    goodsVO.setCostomName("未知用户");
                    goodsVO.setAvatar("");
                }
            } else {
                goodsVO.setCostomName("未知用户");
                goodsVO.setAvatar("");
            }

            // 获取商品标签
            Set<String> tags = redisCache.getGoodsTags(goodsId);
            if (tags != null && !tags.isEmpty()) {
                goodsVO.setTags(new ArrayList<>(tags));
            } else {
                goodsVO.setTags(new ArrayList<>());
            }

            return ResponseResult.okResult(goodsVO);

        } catch (Exception e) {
            log.error("获取商品详情失败，商品ID：{}", goodsId, e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "获取商品详情失败");
        }
    }

    /**
     * 添加商品
     */
    @Override
    @Transactional
    public ResponseResult addGoods(AddGoodsDTO addGoodsDTO) {
        try {
            // 参数验证
            if (addGoodsDTO.getGoodsName() == null || addGoodsDTO.getGoodsName().trim().isEmpty()) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "商品名称不能为空");
            }

            // 转换为实体
            Goods goods = BeanCopyUtils.copyBean(addGoodsDTO, Goods.class);

            // 设置默认值
            Date now = new Date();
            goods.setCreateTime(now);
            goods.setUpdateTime(now);

            // 如果没有状态，默认设置为下架
            if (goods.getGoodsStatus() == null) {
                goods.setGoodsStatus("下架");
            }

            // 如果没有库存，默认设置为0
            if (goods.getStockQuantity() == null) {
                goods.setStockQuantity(0);
            }

            // 保存到数据库
            boolean saved = save(goods);
            if (!saved) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "保存商品失败");
            }

            // 保存标签到Redis
            if (addGoodsDTO.getTags() != null && !addGoodsDTO.getTags().isEmpty()) {
                redisCache.addGoodsTags(goods.getId(), addGoodsDTO.getTags());
            }

            // 更新全局标签
            updateGlobalTags(addGoodsDTO.getTags());

            log.info("商品添加成功，商品ID：{}，商品名称：{}", goods.getId(), goods.getGoodsName());
            return ResponseResult.okResult("商品添加成功");

        } catch (Exception e) {
            log.error("添加商品失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "添加商品失败");
        }
    }

    /**
     * 更新商品
     */
    @Override
    @Transactional
    public ResponseResult updateGoods(UpdateGoodsDTO updateGoodsDTO) {
        try {
            // 参数验证
            if (updateGoodsDTO.getId() == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "商品ID不能为空");
            }

            // 检查商品是否存在
            Goods existingGoods = getById(updateGoodsDTO.getId());
            if (existingGoods == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.valueOf("商品不存在"));
            }

            // 转换为实体
            Goods goods = BeanCopyUtils.copyBean(updateGoodsDTO, Goods.class);

            // 设置更新时间
            goods.setUpdateTime(new Date());

            // 更新数据库
            boolean updated = updateById(goods);
            if (!updated) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "更新商品失败");
            }

            // 更新标签到Redis
            if (updateGoodsDTO.getTags() != null) {
                redisCache.updateGoodsTags(goods.getId(), updateGoodsDTO.getTags());

                // 更新全局标签
                updateGlobalTags(updateGoodsDTO.getTags());
            }

            log.info("商品更新成功，商品ID：{}", goods.getId());
            return ResponseResult.okResult("商品更新成功");

        } catch (Exception e) {
            log.error("更新商品失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "更新商品失败");
        }
    }

    /**
     * 删除商品
     */
    @Override
    @Transactional
    public ResponseResult deleteGoods(Long id) {
        try {
            // 参数验证
            if (id == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "商品ID不能为空");
            }

            // 检查商品是否存在
            Goods goods = getById(id);
            if (goods == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.valueOf("商品不存在"));
            }

            // 检查商品是否可以删除（这里可以根据业务需求添加更多检查）
            if ("上架".equals(goods.getGoodsStatus())) {
                return ResponseResult.errorResult(AppHttpCodeEnum.OPERATION_NOT_ALLOWED,
                        "商品【" + goods.getGoodsName() + "】处于上架状态，请先下架再删除");
            }

            // 删除商品标签
            redisCache.deleteGoodsTags(id);

            // 删除商品
            boolean deleted = removeById(id);
            if (!deleted) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "删除商品失败");
            }

            log.info("商品删除成功，商品ID：{}，商品名称：{}", id, goods.getGoodsName());
            return ResponseResult.okResult("商品删除成功");

        } catch (Exception e) {
            log.error("删除商品失败，商品ID：{}", id, e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "删除商品失败");
        }
    }

    /**
     * 根据标签查询商品
     */
    @Override
    public ResponseResult getGoodsByTags(List<String> tags, String operator, Integer pageNum, Integer pageSize) {
        try {
            if (tags == null || tags.isEmpty()) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "标签不能为空");
            }

            // 获取商品ID集合
            Set<Long> goodsIds = redisCache.getGoodsIdsByTags(tags, operator != null ? operator : "OR");

            if (goodsIds == null || goodsIds.isEmpty()) {
                return ResponseResult.okResult(new PageVo(Collections.emptyList(), 0L));
            }

            // 分页参数
            Integer currentPage = pageNum != null ? pageNum : 1;
            Integer currentPageSize = pageSize != null ? pageSize : 10;

            com.baomidou.mybatisplus.extension.plugins.pagination.Page<Goods> page =
                    new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(currentPage, currentPageSize);

            // 查询商品
            LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.in(Goods::getId, goodsIds);
            queryWrapper.orderByDesc(Goods::getCreateTime);

            page(page, queryWrapper);

            // 转换为VO列表
            List<GoodsVO> voList = convertGoodsToVO(page.getRecords());

            PageVo pageVo = new PageVo(voList, page.getTotal());
            return ResponseResult.okResult(pageVo);

        } catch (Exception e) {
            log.error("根据标签查询商品失败，标签：{}", tags, e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "根据标签查询商品失败");
        }
    }

    /**
     * 获取商品的标签
     */
    @Override
    public ResponseResult getGoodsTags(Long goodsId) {
        try {
            if (goodsId == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "商品ID不能为空");
            }

            Set<String> tags = redisCache.getGoodsTags(goodsId);
            List<String> tagList = tags != null ? new ArrayList<>(tags) : new ArrayList<>();

            return ResponseResult.okResult(tagList);

        } catch (Exception e) {
            log.error("获取商品标签失败，商品ID：{}", goodsId, e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "获取商品标签失败");
        }
    }

    /**
     * 批量更新商品标签
     */
    @Override
    @Transactional
    public ResponseResult batchUpdateTags(Map<Long, List<String>> goodsTagsMap) {
        try {
            if (goodsTagsMap == null || goodsTagsMap.isEmpty()) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "参数不能为空");
            }

            List<String> allNewTags = new ArrayList<>();

            // 遍历更新每个商品的标签
            for (Map.Entry<Long, List<String>> entry : goodsTagsMap.entrySet()) {
                Long goodsId = entry.getKey();
                List<String> tags = entry.getValue();

                // 检查商品是否存在
                Goods goods = getById(goodsId);
                if (goods == null) {
                    log.warn("商品不存在，商品ID：{}，跳过标签更新", goodsId);
                    continue;
                }

                // 更新标签
                redisCache.updateGoodsTags(goodsId, tags);

                // 收集所有新标签
                if (tags != null) {
                    allNewTags.addAll(tags);
                }
            }

            // 更新全局标签
            updateGlobalTags(allNewTags);

            log.info("批量更新商品标签成功，涉及商品数量：{}", goodsTagsMap.size());
            return ResponseResult.okResult("批量更新商品标签成功");

        } catch (Exception e) {
            log.error("批量更新商品标签失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "批量更新商品标签失败");
        }
    }

    /**
     * 获取所有标签
     */
    /**
     * 获取所有标签
     */
    @Override
    public ResponseResult getAllTags() {
        try {
            Set<String> allTags = getAllTagsFromRedis();

            if (allTags.isEmpty()) {
                // 如果Redis中没有标签，返回一些默认标签
                Set<String> defaultTags = new HashSet<>(Arrays.asList(
                        "闲置", "自营", "包邮", "全新", "转卖",
                        "电子产品", "书籍", "服装", "家居", "二手",
                        "数码", "家电", "玩具", "运动户外", "美妆",
                        "食品", "母婴", "办公", "汽车用品", "收藏品"
                ));

                // 将默认标签添加到Redis中
                redisCache.setCacheSet("all:tags", defaultTags);
                allTags = defaultTags;
            }

            List<String> tagList = new ArrayList<>(allTags);
            Collections.sort(tagList);

            return ResponseResult.okResult(tagList);

        } catch (Exception e) {
            log.error("获取所有标签失败", e);
            // 出错时返回默认标签
            List<String> defaultTags = Arrays.asList("闲置", "自营", "包邮", "全新", "转卖");
            return ResponseResult.okResult(defaultTags);
        }
    }

    /**
     * 获取热门标签
     */
    @Override
    public ResponseResult getHotTags(Integer limit) {
        try {
            Set<String> allTags = getAllTagsFromRedis();
            List<String> tagList = new ArrayList<>(allTags);

            // 这里可以根据标签使用频率排序，目前简单返回所有标签的前N个
            int maxSize = limit != null && limit > 0 ? Math.min(limit, tagList.size()) : Math.min(10, tagList.size());
            List<String> result = tagList.subList(0, Math.min(maxSize, tagList.size()));

            return ResponseResult.okResult(result);

        } catch (Exception e) {
            log.error("获取热门标签失败", e);
            List<String> defaultTags = Arrays.asList("闲置", "自营", "包邮", "全新", "转卖");
            return ResponseResult.okResult(defaultTags);
        }
    }

    // ============ 私有辅助方法 ============

    /**
     * 将商品列表转换为VO列表
     */
    private List<GoodsVO> convertGoodsToVO(List<Goods> goodsList) {
        if (goodsList == null || goodsList.isEmpty()) {
            return Collections.emptyList();
        }

        List<GoodsVO> voList = new ArrayList<>();

        for (Goods goods : goodsList) {
            GoodsVO goodsVO = BeanCopyUtils.copyBean(goods, GoodsVO.class);

            // 获取卖家信息
            if (goods.getCostomId() != null) {
                try {
                    String costomName = costomService.getUserName(goods.getCostomId());
                    String avatar = costomService.getAvatar(goods.getCostomId());
                    goodsVO.setCostomName(costomName);
                    goodsVO.setAvatar(avatar);
                } catch (Exception e) {
                    log.warn("获取卖家信息失败，商品ID：{}", goods.getId(), e);
                    goodsVO.setCostomName("未知用户");
                    goodsVO.setAvatar("");
                }
            } else {
                goodsVO.setCostomName("未知用户");
                goodsVO.setAvatar("");
            }

            // 获取商品标签
            Set<String> tags = redisCache.getGoodsTags(goods.getId());
            if (tags != null && !tags.isEmpty()) {
                goodsVO.setTags(new ArrayList<>(tags));
            } else {
                // 如果Redis中没有标签，尝试从备注中提取
                String remark = goods.getRemark();
                if (remark != null && !remark.isEmpty()) {
                    String[] remarkTags = remark.split("，");
                    List<String> tagList = Arrays.asList(remarkTags);
                    goodsVO.setTags(tagList);

                    // 同时保存到Redis中
                    redisCache.addGoodsTags(goods.getId(), tagList);
                } else {
                    goodsVO.setTags(new ArrayList<>());
                }
            }

            voList.add(goodsVO);
        }

        return voList;
    }

    /**
     * 从Redis获取所有标签
     */
    private Set<String> getAllTagsFromRedis() {
        try {
            Set<String> allTags = redisCache.getCacheSet("all:tags");
            return allTags != null ? allTags : new HashSet<>();
        } catch (Exception e) {
            log.error("从Redis获取所有标签失败", e);
            return new HashSet<>();
        }
    }

    /**
     * 更新全局标签集合
     */
    private void updateGlobalTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return;
        }

        try {
            for (String tag : tags) {
                redisCache.setCacheSetValue("all:tags", tag);
            }
        } catch (Exception e) {
            log.error("更新全局标签失败", e);
        }
    }
}