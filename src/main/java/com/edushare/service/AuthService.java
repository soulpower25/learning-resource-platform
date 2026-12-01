package com.edushare.service;

import com.edushare.common.BizException;
import com.edushare.dto.LoginRequest;
import com.edushare.dto.RegisterRequest;
import com.edushare.entity.User;
import com.edushare.mapper.UserMapper;
import com.edushare.security.SessionUtil;
import com.edushare.util.PasswordUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;

    public User register(RegisterRequest request, HttpSession session) {
        if (userMapper.findByUsername(request.username()) != null) {
            throw new BizException("用户名已被占用");
        }
        User user = new User();
        user.setUsername(request.username().trim());
        user.setPasswordHash(PasswordUtil.hash(user.getUsername(), request.password()));
        user.setNickname(request.nickname().trim());
        user.setEmail(request.email());
        user.setRole("LEARNER");
        user.setPoints(0);
        user.setStatus("ACTIVE");
        userMapper.insert(user);
        SessionUtil.login(session, user);
        return userMapper.findById(user.getId());
    }

    public User login(LoginRequest request, HttpSession session) {
        User user = userMapper.findByUsername(request.username().trim());
        if (user == null || !PasswordUtil.matches(user.getUsername(), request.password(), user.getPasswordHash())) {
            throw new BizException("用户名或密码错误");
        }
        if ("DISABLED".equals(user.getStatus())) {
            throw new BizException(403, "账号已被禁用，请联系管理员");
        }
        String expect = request.role() == null ? "" : request.role().trim().toUpperCase();
        if (!expect.isEmpty()) {
            boolean wantsAdmin = "ADMIN".equals(expect);
            boolean isAdmin = "ADMIN".equals(user.getRole());
            if (wantsAdmin != isAdmin) {
                throw new BizException(wantsAdmin
                        ? "该账号不是管理员账号，请使用普通学习者入口登录"
                        : "管理员账号请从管理员入口登录");
            }
        }
        SessionUtil.login(session, user);
        return user;
    }

    public User currentUser(HttpSession session) {
        Long userId = SessionUtil.userId(session);
        return userId == null ? null : userMapper.findById(userId);
    }
}
