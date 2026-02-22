package com.system.dto.Comment;

import lombok.Data;

@Data
public class AddCommentDTO {
    private Long id;
    private Long costomId;
    private Long articleId;
    private String description;
}
