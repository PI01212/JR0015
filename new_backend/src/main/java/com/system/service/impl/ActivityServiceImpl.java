package com.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.Activity.ActivityFilterDTO;
import com.system.dto.Activity.ActivityListDTO;
import com.system.dto.Activity.AddActivityDTO;
import com.system.dto.Activity.UpdateActivityDTO;
import com.system.dto.Article.ArticleFilterDTO;
import com.system.entity.Activity;
import com.system.entity.Article;
import com.system.entity.CarProduct;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.ActivityMapper;
import com.system.service.ActivityService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.Activity.ActivityVO;
import com.system.vo.Article.ArticleVO;
import com.system.vo.CarProduct.ProductVO;
import com.system.vo.PageVo;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {
    @Override
    public ResponseResult deleteActivity(Long id) {
            // 参数校验
            if (id == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "ID不能为空");
            }

            // 检查商品是否存在
            Activity existingActivity = this.getById(id);
            if (existingActivity == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "数据不存在");
            }

            // 检查商品是否处于上架状态，上架商品不能删除
            if (existingActivity.getStatus()==1 || existingActivity.getStatus()==2) {
                return ResponseResult.errorResult(AppHttpCodeEnum.OPERATION_NOT_ALLOWED,
                        String.format("活动:【%s】处于活跃状态，无法删除。请先将活动取消再删除。", existingActivity.getName()));
            }

            // 删除商品
            boolean deleteResult = this.removeById(id);
            if (!deleteResult) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "活动删除失败");
            }

            return ResponseResult.okResult("活动删除成功");
    }

    @Override
    public ResponseResult updateActivity(UpdateActivityDTO updateActivityDTO) {
        Activity newActivity = BeanCopyUtils.copyBean(updateActivityDTO, Activity.class);
        Date now = new Date();
        updateById(newActivity);
        newActivity.setUpdatedAt(now);
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult getActivityList(ActivityListDTO activityListDTO) {
            Integer currentPage = activityListDTO.getPageNum() != null ? activityListDTO.getPageNum() : 1;
            Integer pageSize = activityListDTO.getPageSize() != null ? activityListDTO.getPageSize() : 10;

            ActivityFilterDTO filter = activityListDTO.getFilterForm();
            Page<Activity> page = new Page<>(currentPage, pageSize);

            LambdaQueryWrapper<Activity> queryWrapper = new LambdaQueryWrapper<>();

            if (filter != null) {
                if (filter.getStatus() != null) {
                    queryWrapper.eq(Activity::getStatus, filter.getStatus());
                }

                if (filter.getName() != null && !filter.getName().trim().isEmpty()) {
                    queryWrapper.like(Activity::getName, filter.getName().trim());
                }


            }

            queryWrapper.orderByAsc(Activity::getId);

            // 执行分页查询
            page(page, queryWrapper);

            // 获取数据
            List<Activity> activityList = page.getRecords();

            // 封装VO
            List<ActivityVO> VoList = BeanCopyUtils.copyBeanList(activityList, ActivityVO.class);

            // 返回结果
            PageVo pageVo = new PageVo(VoList, page.getTotal());
            return ResponseResult.okResult(pageVo);
    }

    @Override
    public ResponseResult addActivity(AddActivityDTO addActivityDTO) {
        Activity newActivity = BeanCopyUtils.copyBean(addActivityDTO, Activity.class);
        Date now = new Date();
        newActivity.setCreatedAt(now);
        newActivity.setUpdatedAt(now);
        newActivity.setStatus(1);
        save(newActivity);

        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult getAllActivity() {
        // 创建一个查询条件，默认按活动开始时间降序排列，让最近的活动显示在前面
        LambdaQueryWrapper<Activity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Activity::getStartTime);

        // 查询所有活动
        List<Activity> activityList = list(queryWrapper);

        // 如果列表为空，返回空列表而不是null
        if (activityList == null || activityList.isEmpty()) {
            return ResponseResult.okResult();
        }

        // 转换为VO对象列表
        List<ActivityVO> activityVOList = BeanCopyUtils.copyBeanList(activityList, ActivityVO.class);

        return ResponseResult.okResult(activityVOList);
    }
}
