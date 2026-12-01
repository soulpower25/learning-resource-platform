package com.edushare.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Comment {

    private Long id;
    private Long resourceId;
    private Long userId;
    private Long parentId;
    private String content;
    private String status;
    private LocalDateTime createdAt;

    /** 关联展示字段（非表字段） */
    private String nickname;
    private String avatar;
    private String replyToNickname;
}
