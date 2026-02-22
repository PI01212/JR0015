package com.system.vo.Comment;

import lombok.Data;

import java.util.Date;

@Data
public class CommentVo {
    // 评论ID
    private Long id;
    // 用户ID
    private Long costomId;
    // 用户名称
    private String userName;
    // 用户头像
    private String avatar;
    // 评论内容
    private String description;
    // 评论时间
    private Date createTime;
}
