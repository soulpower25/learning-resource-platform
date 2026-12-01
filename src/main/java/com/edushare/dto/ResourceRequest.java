package com.edushare.dto;

/**
 * 资源新增 / 编辑 / 保存草稿请求。
 * submit=true 表示提交审核，false 表示保存草稿。
 */
public record ResourceRequest(
        String title,
        String description,
        Long categoryId,
        String type,
        String fileName,
        String fileUrl,
        Long fileSize,
        String coverUrl,
        String tags,
        Boolean submit) {
}
