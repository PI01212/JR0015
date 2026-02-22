package com.system.dto.Article;

import lombok.Data;

@Data
public class ArticleFilterDTO {
    private String title;
    private Long authorCustomId;
    private Integer status;
}
