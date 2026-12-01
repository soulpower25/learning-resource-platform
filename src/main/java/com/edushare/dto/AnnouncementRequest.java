package com.edushare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnnouncementRequest(
        @NotBlank(message = "公告标题不能为空")
        @Size(max = 150, message = "标题最多 150 个字符")
        String title,

        String content,

        /** DRAFT / PUBLISHED */
        String status) {
}
