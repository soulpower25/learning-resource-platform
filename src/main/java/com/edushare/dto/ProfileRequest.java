package com.edushare.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record ProfileRequest(
        @Size(max = 50, message = "用户名最多 50 个字符") String username,
        @Size(max = 50, message = "昵称最多 50 个字符") String nickname,
        @Email(message = "邮箱格式不正确") String email,
        String avatar,
        String password) {
}
