package com.system.dto.Article;


import lombok.Data;

@Data
public class ArticleListDTO {
    private Integer pageNum;  // 当前页码
    private Integer pageSize;     // 每页数量
    private ArticleFilterDTO filterForm; // 查询条件
}
