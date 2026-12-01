package com.edushare.security;

import com.edushare.common.BizException;
import com.edushare.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * HttpSession 会话工具：登录后仅保存用户 id 与角色
 */
public final class SessionUtil {

    public static final String USER_ID = "LOGIN_USER_ID";
    public static final String USER_ROLE = "LOGIN_USER_ROLE";
    public static final String USER_NAME = "LOGIN_USER_NAME";

    private SessionUtil() {
    }

    public static void login(HttpSession session, User user) {
        session.setAttribute(USER_ID, user.getId());
        session.setAttribute(USER_ROLE, user.getRole());
        session.setAttribute(USER_NAME, user.getNickname());
    }

    public static void logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
    }

    public static Long userId(HttpSession session) {
        Object value = session == null ? null : session.getAttribute(USER_ID);
        return value == null ? null : (Long) value;
    }

    public static Long userId(HttpServletRequest request) {
        return userId(request.getSession(false));
    }

    public static Long requireUserId(HttpSession session) {
        Long id = userId(session);
        if (id == null) {
            throw BizException.unauthorized();
        }
        return id;
    }

    public static String role(HttpSession session) {
        Object value = session == null ? null : session.getAttribute(USER_ROLE);
        return value == null ? null : value.toString();
    }

    public static boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(role(session));
    }
}
