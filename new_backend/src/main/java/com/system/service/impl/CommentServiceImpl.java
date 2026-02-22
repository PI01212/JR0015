package com.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.Comment.AddCommentDTO;
import com.system.entity.*;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.CommentMapper;
import com.system.service.CommentService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.Comment.CommentVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment>implements CommentService {

    @Autowired
    private CommentMapper commentMapper;
    @Override
    public ResponseResult getCommentFromArticle(Long articleId) {
        try {
            // 参数校验
            if (articleId == null || articleId <= 0) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
            }

            // 查询评论列表
            List<CommentVo> comments = commentMapper.getCommentsByArticleId(articleId);
            // 返回成功结果
            return ResponseResult.okResult( comments);

        } catch (Exception e) {
            // 记录日志
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
        }

    @Override
    public ResponseResult addComment(AddCommentDTO addCommentDTO) {
        Comment newComment = BeanCopyUtils.copyBean(addCommentDTO, Comment.class);
        Date now = new Date();
        newComment.setCreateTime(now);
        save(newComment);
        return ResponseResult.okResult();
    }
}
