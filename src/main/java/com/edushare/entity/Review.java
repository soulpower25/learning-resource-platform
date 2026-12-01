package com.edushare.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Review {

    private Long id;
    private Long resourceId;
    private Long adminId;
    private String result;
    private String reason;
    private LocalDateTime createdAt;

    /** 关联展示字段（非表字段） */
    private String resourceTitle;
    private String adminName;
}
