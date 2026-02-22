package com.system.dto.config;

import lombok.Data;
import org.codehaus.jettison.json.JSONObject;

import java.util.Map;

@Data
public class UpdateConfigDTO {
    private String carName;
    private Long id;
    private String imageURL;
    private String description;
    private String href;
    private Integer status;
    private String type;
    // 使用 Map 接收前端传递的 JSON 对象
    private Map<String, Object> salesData;
}
