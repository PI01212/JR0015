package com.system.vo.Config;

import com.fasterxml.jackson.annotation.JsonRawValue;
import lombok.Data;

@Data
public class ConfigVO {
    private Long id;
    private String imageURL;
    private String description;
    private String href;
    private Integer status;
    private String type;
    private String carName;
    @JsonRawValue
    private String salesData;
}
