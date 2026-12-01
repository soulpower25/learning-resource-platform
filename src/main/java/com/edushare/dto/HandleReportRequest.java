package com.edushare.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 举报处理：action 取值 DELETE_RESOURCE / DELETE_COMMENT / IGNORE
 */
public record HandleReportRequest(
        @NotBlank(message = "请选择处理动作") String action,
        String result) {
}
