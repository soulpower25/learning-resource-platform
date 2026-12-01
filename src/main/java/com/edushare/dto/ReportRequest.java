package com.edushare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReportRequest(
        @NotBlank(message = "请选择举报对象类型") String targetType,
        @NotNull(message = "请选择举报对象") Long targetId,
        @NotBlank(message = "请填写举报原因")
        @Size(max = 500, message = "举报原因最多 500 个字符")
        String reason) {
}
