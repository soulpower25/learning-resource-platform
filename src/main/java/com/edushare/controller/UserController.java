package com.edushare.controller;

import com.edushare.common.Result;
import com.edushare.dto.PasswordRequest;
import com.edushare.dto.ProfileRequest;
import com.edushare.entity.User;
import com.edushare.security.PublicApi;
import com.edushare.security.SessionUtil;
import com.edushare.service.FollowService;
import com.edushare.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final FollowService followService;

    @PublicApi
    @GetMapping("/api/users/{id}")
    public Result<Map<String, Object>> profile(@PathVariable Long id, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Long viewerId = SessionUtil.userId(session);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", userService.profile(id));
        data.put("following", followService.isFollowing(viewerId, id));
        return Result.ok(data);
    }

    @PutMapping("/api/users/me")
    public Result<User> updateProfile(@Valid @RequestBody ProfileRequest request, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        return Result.ok("资料已更新", userService.updateProfile(userId, request));
    }

    @PutMapping("/api/users/me/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordRequest request, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        userService.changePassword(userId, request);
        return Result.ok("密码修改成功", null);
    }
}
