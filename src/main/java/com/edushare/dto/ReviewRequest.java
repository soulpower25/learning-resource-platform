package com.edushare.dto;

import jakarta.validation.constraints.NotBlank;

public record ReviewRequest(
        @NotBlank(message = "请选择审核结果") String result,
        String reason) {
}
