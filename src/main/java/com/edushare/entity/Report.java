package com.edushare.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Report {

    private Long id;
    private String targetType;
    private Long targetId;
    private Long reporterId;
    private String reason;
    private String status;
    private String handleResult;
    private Long handlerId;
    private LocalDateTime createdAt;
    private LocalDateTime handledAt;

    /** 关联展示字段（非表字段） */
    private String reporterName;
    private String targetTitle;
    private String handlerName;
}
