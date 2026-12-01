package com.edushare.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Announcement {

    private Long id;
    private String title;
    private String content;
    private Long authorId;
    private String status;
    private Integer views;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** 关联展示字段（非表字段） */
    private String authorName;
}
