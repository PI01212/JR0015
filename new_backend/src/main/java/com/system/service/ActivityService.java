package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.Activity.ActivityListDTO;
import com.system.dto.Activity.AddActivityDTO;
import com.system.dto.Activity.UpdateActivityDTO;
import com.system.entity.Activity;
import com.system.entity.ResponseResult;

public interface ActivityService extends IService<Activity> {
    ResponseResult deleteActivity(Long id);

    ResponseResult updateActivity(UpdateActivityDTO updateActivityDTO);

    ResponseResult getActivityList(ActivityListDTO activityListDTO);

    ResponseResult addActivity(AddActivityDTO addActivityDTO);

    ResponseResult getAllActivity();
}
