package com.system.vo.Activity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class ActivityVO {
    private Long id;
    private String name;
    private String description;
    private Date startTime;
    private Date endTime;
    private String location;
    private Integer status;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private String imageUrl;
}
