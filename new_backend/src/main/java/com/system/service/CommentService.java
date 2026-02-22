package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.Comment.AddCommentDTO;
import com.system.entity.Comment;
import com.system.entity.ResponseResult;

public interface CommentService extends IService<Comment> {
    ResponseResult getCommentFromArticle(Long articleId);

    ResponseResult addComment(AddCommentDTO addCommentDTO);
}
