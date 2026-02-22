package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.config.AddConfigDTO;
import com.system.dto.config.ConfigListDTO;
import com.system.dto.config.UpdateConfigDTO;
import com.system.entity.Config;
import com.system.entity.ResponseResult;

public interface ConfigService extends IService<Config> {
    ResponseResult getImageURL();

    ResponseResult getConfigList(ConfigListDTO configListDTO);

    ResponseResult addConfig(AddConfigDTO addConfigDTO);

    ResponseResult updateConfig(UpdateConfigDTO updateConfigDTO);

    ResponseResult deleteConfig(Long id);
}
