package com.edushare.controller;

import com.edushare.common.Result;
import com.edushare.entity.Resource;
import com.edushare.security.PublicApi;
import com.edushare.security.SessionUtil;
import com.edushare.service.FavoriteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/api/resources/{id}/favorite")
    public Result<Map<String, Object>> add(@PathVariable Long id, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        favoriteService.add(userId, id);
        return Result.ok("已加入收藏", favoriteState(id, userId));
    }

    @DeleteMapping("/api/resources/{id}/favorite")
    public Result<Map<String, Object>> remove(@PathVariable Long id, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        favoriteService.remove(userId, id);
        return Result.ok("已取消收藏", favoriteState(id, userId));
    }

    @PublicApi
    @GetMapping("/api/resources/{id}/favorite")
    public Result<Map<String, Object>> status(@PathVariable Long id, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return Result.ok(favoriteState(id, SessionUtil.userId(session)));
    }

    @GetMapping("/api/favorites")
    public Result<List<Resource>> mine(HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        return Result.ok(favoriteService.list(userId));
    }

    private Map<String, Object> favoriteState(Long resourceId, Long userId) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("resourceId", resourceId);
        data.put("favorited", favoriteService.isFavorited(userId, resourceId));
        data.put("favoriteCount", favoriteService.count(resourceId));
        return data;
    }
}
