package com.edushare.controller;

import com.edushare.common.Result;
import com.edushare.entity.User;
import com.edushare.security.PublicApi;
import com.edushare.security.SessionUtil;
import com.edushare.service.FollowService;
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
public class FollowController {

    private final FollowService followService;

    @PostMapping("/api/users/{id}/follow")
    public Result<Map<String, Object>> follow(@PathVariable Long id, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        followService.follow(userId, id);
        return Result.ok("关注成功", followState(userId, id));
    }

    @DeleteMapping("/api/users/{id}/follow")
    public Result<Map<String, Object>> unfollow(@PathVariable Long id, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        followService.unfollow(userId, id);
        return Result.ok("已取消关注", followState(userId, id));
    }

    @PublicApi
    @GetMapping("/api/users/{id}/followers")
    public Result<List<User>> followers(@PathVariable Long id) {
        return Result.ok(followService.followers(id));
    }

    @PublicApi
    @GetMapping("/api/users/{id}/following")
    public Result<List<User>> following(@PathVariable Long id) {
        return Result.ok(followService.following(id));
    }

    @PublicApi
    @GetMapping("/api/users/{id}/follow")
    public Result<Map<String, Object>> status(@PathVariable Long id, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return Result.ok(followState(SessionUtil.userId(session), id));
    }

    private Map<String, Object> followState(Long followerId, Long followeeId) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", followeeId);
        data.put("following", followService.isFollowing(followerId, followeeId));
        return data;
    }
}
