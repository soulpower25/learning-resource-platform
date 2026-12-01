package com.edushare.controller;

import com.edushare.common.Result;
import com.edushare.dto.LoginRequest;
import com.edushare.dto.RegisterRequest;
import com.edushare.entity.User;
import com.edushare.security.PublicApi;
import com.edushare.security.SessionUtil;
import com.edushare.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PublicApi
    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody RegisterRequest request, HttpSession session) {
        return Result.ok("注册成功", authService.register(request, session));
    }

    @PublicApi
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        User user = authService.login(request, session);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", user);
        data.put("role", user.getRole());
        return Result.ok("登录成功", data);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        SessionUtil.logout(session);
        return Result.ok("已退出登录", null);
    }

    @PublicApi
    @GetMapping("/me")
    public Result<User> me(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return Result.ok(authService.currentUser(session));
    }
}
