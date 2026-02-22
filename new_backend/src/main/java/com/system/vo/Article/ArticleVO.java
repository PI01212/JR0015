package com.system.vo.Article;

import lombok.Data;

import java.util.Date;

@Data
public class ArticleVO {
    private Long id;
    private String title;
    private Long authorCustomId;
    private String authorName;
    private String summary;
    private String coverImage;
    private String description;
    private Integer status;
    private Date createTime;
}
