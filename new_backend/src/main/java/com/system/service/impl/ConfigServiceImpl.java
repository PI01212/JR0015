package com.system.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.CarProduct.ProductFilterDTO;
import com.system.dto.config.AddConfigDTO;
import com.system.dto.config.ConfigFilterDTO;
import com.system.dto.config.ConfigListDTO;
import com.system.dto.config.UpdateConfigDTO;
import com.system.entity.*;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.ConfigMapper;
import com.system.service.ConfigService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.CarProduct.ProductVO;
import com.system.vo.Config.ConfigVO;
import com.system.vo.PageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class ConfigServiceImpl extends ServiceImpl<ConfigMapper, Config> implements ConfigService {
   @Autowired
   private ConfigMapper configMapper;
    @Override
    public ResponseResult getImageURL() {
        try {
            // 方式1: 直接查询所有数据，不添加条件
            List<Map<String, Object>> result = configMapper.selectMaps(
                    Wrappers.<Config>query()
                            .select("id", "imageURL","href","status","type","carName","description","sales_data")
            );

            if (result == null || result.isEmpty()) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
            }

            return ResponseResult.okResult(result);

        } catch (Exception e) {
            log.error("获取ID和image列表失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    @Override
    public ResponseResult getConfigList(ConfigListDTO configListDTO) {
        Integer currentPage = configListDTO.getPageNum() != null ? configListDTO.getPageNum() : 1;
        Integer pageSize = configListDTO.getPageSize() != null ? configListDTO.getPageSize() : 10;

        ConfigFilterDTO filter = configListDTO.getFilterForm();
        Page<Config> page = new Page<>(currentPage, pageSize);

        // 构建查询条件
        LambdaQueryWrapper<Config> queryWrapper = new LambdaQueryWrapper<>();

        if (filter.getDescription() != null && !filter.getDescription().trim().isEmpty()) {
            queryWrapper.like(Config::getDescription, filter.getDescription().trim());
        }
        if (filter.getCarName() != null && !filter.getCarName().trim().isEmpty()) {
            queryWrapper.like(Config::getCarName, filter.getCarName().trim());
        }
        if (filter.getType() != null && !filter.getType().trim().isEmpty()) {
            queryWrapper.like(Config::getType, filter.getType().trim());
        }
        if (filter.getStatus() != null) {
            queryWrapper.eq(Config::getStatus, filter.getStatus());
        }

        queryWrapper.orderByAsc(Config::getId);

        // 执行分页查询
        page(page, queryWrapper);

        // 获取数据
        List<Config> list = page.getRecords();

        // 调试：检查数据
        System.out.println("=== 最终解决方案调试 ===");
        for (Config config : list) {
            System.out.println("ID: " + config.getId() + ", salesData: " + config.getSalesData());
        }

        // 手动转换为 VO，确保数据正确
        List<ConfigVO> voList = new ArrayList<>();
        for (Config config : list) {
            ConfigVO vo = new ConfigVO();
            vo.setId(config.getId());
            vo.setImageURL(config.getImageURL());
            vo.setDescription(config.getDescription());
            vo.setHref(config.getHref());
            vo.setStatus(config.getStatus());
            vo.setType(config.getType());
            vo.setCarName(config.getCarName());

            // 直接复制 salesData 字符串
            String salesDataStr = config.getSalesData();
            if (salesDataStr == null || salesDataStr.trim().isEmpty() || salesDataStr.trim().equals("null")) {
                vo.setSalesData("{}");
            } else {
                vo.setSalesData(salesDataStr);
            }

            voList.add(vo);
        }

        // 返回结果
        PageVo pageVo = new PageVo(voList, page.getTotal());
        return ResponseResult.okResult(pageVo);
    }
    // JSONObject 转换为 Map 的辅助方法
    private Map<String, Object> convertJSONObjectToMap(org.codehaus.jettison.json.JSONObject jsonObject) {
        Map<String, Object> map = new java.util.HashMap<>();
        try {
            if (jsonObject != null) {
                java.util.Iterator<String> keys = jsonObject.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    Object value = jsonObject.get(key);
                    map.put(key, value);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }
    @Override
    public ResponseResult updateConfig(UpdateConfigDTO updateConfigDTO) {
        System.out.println("=== updateConfig 方法开始 ===");
        System.out.println("接收到的 DTO: " + updateConfigDTO);
        System.out.println("salesData 值: " + updateConfigDTO.getSalesData());

        // 查找现有记录
        Config config = this.getById(updateConfigDTO.getId());
        if (config == null) {
            return ResponseResult.errorResult(String.valueOf(404), "数据不存在");
        }

        // 更新基本字段
        config.setImageURL(updateConfigDTO.getImageURL());
        config.setDescription(updateConfigDTO.getDescription());
        config.setHref(updateConfigDTO.getHref());
        config.setStatus(updateConfigDTO.getStatus());
        config.setType(updateConfigDTO.getType());
        config.setCarName(updateConfigDTO.getCarName());

        // 处理 salesData
        Object salesDataObj = updateConfigDTO.getSalesData();
        if (salesDataObj != null) {
            try {
                // 将对象转换为 JSON 字符串
                String salesDataJson = JSON.toJSONString(salesDataObj);
                System.out.println("转换后的 salesData JSON: " + salesDataJson);

                // 验证是否为有效的 JSON
                if (isValidJson(salesDataJson)) {
                    config.setSalesData(salesDataJson);
                } else {
                    System.err.println("salesData 不是有效的 JSON");
                    config.setSalesData("{}");
                }
            } catch (Exception e) {
                System.err.println("转换 salesData 失败: " + e.getMessage());
                config.setSalesData("{}");
            }
        } else {
            System.out.println("salesData 为 null");
            config.setSalesData("{}");
        }

        System.out.println("即将保存的 Config - salesData: " + config.getSalesData());

        // 保存更新
        boolean success = this.updateById(config);

        if (success) {
            return ResponseResult.okResult();
        } else {
            return ResponseResult.errorResult(String.valueOf(500), "系统错误");
        }
    }

    @Override
    public ResponseResult addConfig(AddConfigDTO addConfigDTO) {
        System.out.println("=== addConfig 方法开始 ===");
        System.out.println("接收到的 DTO: " + addConfigDTO);
        System.out.println("salesData 值: " + addConfigDTO.getSalesData());

        Config newConfig = new Config();

        // 设置基本字段
        newConfig.setImageURL(addConfigDTO.getImageURL());
        newConfig.setDescription(addConfigDTO.getDescription());
        newConfig.setHref(addConfigDTO.getHref());
        newConfig.setStatus(addConfigDTO.getStatus());
        newConfig.setType(addConfigDTO.getType());
        newConfig.setCarName(addConfigDTO.getCarName());

        // 处理 salesData
        Object salesDataObj = addConfigDTO.getSalesData();
        if (salesDataObj != null) {
            try {
                String salesDataJson = JSON.toJSONString(salesDataObj);
                System.out.println("转换后的 salesData JSON: " + salesDataJson);

                if (isValidJson(salesDataJson)) {
                    newConfig.setSalesData(salesDataJson);
                } else {
                    newConfig.setSalesData("{}");
                }
            } catch (Exception e) {
                System.err.println("转换 salesData 失败: " + e.getMessage());
                newConfig.setSalesData("{}");
            }
        } else {
            newConfig.setSalesData("{}");
        }

        System.out.println("即将保存的新 Config - salesData: " + newConfig.getSalesData());

        save(newConfig);
        return ResponseResult.okResult();
    }

    // 验证 JSON 格式的辅助方法
    private boolean isValidJson(String jsonStr) {
        try {
            if (jsonStr == null || jsonStr.trim().isEmpty()) {
                return false;
            }

            String trimmed = jsonStr.trim();
            if ((trimmed.startsWith("{") && trimmed.endsWith("}")) ||
                    (trimmed.startsWith("[") && trimmed.endsWith("]"))) {
                // 尝试解析以验证
                Object parsed = JSON.parse(trimmed);
                return parsed != null;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public ResponseResult deleteConfig(Long id) {
        // 删除商品
        boolean deleteResult = this.removeById(id);
        if (!deleteResult) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "配置删除失败");
        }

        return ResponseResult.okResult("配置删除成功");
    }
}
