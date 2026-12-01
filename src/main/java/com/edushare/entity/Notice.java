package com.edushare.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Notice {

    private Long id;
    private Long userId;
    private String type;
    private String title;
    private String content;
    private Long relatedId;
    private Boolean isRead;
    private LocalDateTime createdAt;
}
