package com.edushare.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class Resource {

    private Long id;
    private String title;
    private String description;
    private Long categoryId;
    private String type;
    private String fileName;
    private String fileUrl;
    private Long fileSize;
    private String coverUrl;
    private Long uploaderId;
    private String status;
    private String rejectReason;
    private Integer viewCount;
    private Integer downloadCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastSavedAt;
    private LocalDateTime publishedAt;

    /** 关联展示字段（非表字段） */
    private String uploaderName;
    private String uploaderAvatar;
    private String categoryName;
    private List<Tag> tags;
    private Boolean favorited;
    private Long commentCount;
}
