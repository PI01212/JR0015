package com.system.dto.Activity;

import lombok.Data;

@Data
public class ActivityFilterDTO {

    // 活动名称
    private String name;

    // 活动状态：0-未开始，1-进行中，2-已结束，3-已取消
    private Integer status;

}
