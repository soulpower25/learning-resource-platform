package com.edushare.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Favorite {

    private Long id;
    private Long userId;
    private Long resourceId;
    private LocalDateTime createdAt;
}
