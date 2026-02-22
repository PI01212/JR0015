package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.Goods.AddGoodsDTO;
import com.system.dto.Goods.GoodsListDTO;
import com.system.dto.Goods.UpdateGoodsDTO;
import com.system.entity.Goods;
import com.system.entity.ResponseResult;

import java.util.List;
import java.util.Map;

public interface GoodsService extends IService<Goods> {
    ResponseResult getGoodsList(GoodsListDTO goodsListDTO);

    ResponseResult addGoods(AddGoodsDTO addGoodsDTO);

    ResponseResult updateGoods(UpdateGoodsDTO updateGoodsDTO);

    ResponseResult deleteGoods(Long id);

    ResponseResult getAllGoods();

    ResponseResult getGoodsByTags(List<String> tags, String operator, Integer pageNum, Integer pageSize);

    ResponseResult getGoodsTags(Long goodsId);

    ResponseResult batchUpdateTags(Map<Long, List<String>> goodsTagsMap);

    ResponseResult getHotTags(Integer limit);

    ResponseResult getAllTags();

    ResponseResult getGoodsDetail(Long goodsId);
}
