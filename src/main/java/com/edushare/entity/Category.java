package com.edushare.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Category {

    private Long id;
    private String name;
    private String icon;
    private Integer sort;
    private LocalDateTime createdAt;

    /** 已发布资源数量（非表字段） */
    private Long resourceCount;
}
