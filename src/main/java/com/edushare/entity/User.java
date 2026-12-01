package com.edushare.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体
 */
@Data
public class User {

    private Long id;
    private String username;

    @JsonIgnore
    private String passwordHash;

    private String nickname;
    private String email;
    private String avatar;
    private String role;
    private Integer points;
    private String status;
    private LocalDateTime createdAt;

    /** 统计字段（非表字段） */
    private Long resourceCount;
    private Long followerCount;
    private Long followingCount;
    private Long favoriteCount;
}
