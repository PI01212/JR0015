package com.system.dto.Article;

import lombok.Data;

import java.util.Date;


@Data
public class AddArticleDTO {
    private String title;
    private Long authorCustomId;
    private String summary;
    private String coverImage;
    private String description;

}
