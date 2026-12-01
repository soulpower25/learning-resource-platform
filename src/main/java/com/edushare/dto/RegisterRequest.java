package com.edushare.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "请输入用户名")
        @Size(min = 2, max = 50, message = "用户名长度需为 2-50 个字符")
        String username,

        @NotBlank(message = "请输入密码")
        @Size(min = 8, max = 20, message = "密码长度需为 8-20 位")
        String password,

        @NotBlank(message = "请输入昵称")
        @Size(max = 50, message = "昵称最多 50 个字符")
        String nickname,

        @Email(message = "邮箱格式不正确")
        String email) {
}
