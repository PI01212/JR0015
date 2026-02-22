package com.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.system.entity.Comment;
import com.system.vo.Comment.CommentVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    @Select("SELECT c.id, c.costom_id, co.username as userName, co.avatar, c.description, c.create_time " +
            "FROM comment c " +
            "LEFT JOIN costom co ON c.costom_id = co.id " +
            "WHERE c.article_id = #{articleId} " +
            "ORDER BY c.create_time DESC")
    List<CommentVo> getCommentsByArticleId(@Param("articleId") Long articleId);
}
