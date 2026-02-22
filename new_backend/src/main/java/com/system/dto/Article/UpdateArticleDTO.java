package com.system.dto.Article;

import lombok.Data;

import java.util.Date;

@Data
public class UpdateArticleDTO {
    private Long id;
    private String title;
    private Long authorCustomId;
    private String summary;
    private String coverImage;
    private Integer status;
    private String description;
}
