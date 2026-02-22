package com.system.dto.Activity;

import com.system.dto.Article.ArticleFilterDTO;
import lombok.Data;

@Data
public class ActivityListDTO {
    private Integer pageNum;  // 当前页码
    private Integer pageSize;     // 每页数量
    private ActivityFilterDTO filterForm; // 查询条件
}
