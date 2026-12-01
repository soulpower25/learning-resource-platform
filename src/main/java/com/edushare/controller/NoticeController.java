package com.edushare.controller;

import com.edushare.common.Result;
import com.edushare.entity.Notice;
import com.edushare.security.SessionUtil;
import com.edushare.service.NoticeService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @GetMapping
    public Result<List<Notice>> list(@RequestParam(defaultValue = "50") int limit, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        return Result.ok(noticeService.list(userId, limit));
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Object>> unreadCount(HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("unread", noticeService.unreadCount(userId));
        return Result.ok(data);
    }

    @PostMapping("/{id}/read")
    public Result<Void> markRead(@PathVariable Long id, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        noticeService.markRead(userId, id);
        return Result.ok();
    }

    @PostMapping("/read-all")
    public Result<Void> markAllRead(HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        noticeService.markAllRead(userId);
        return Result.ok("已全部标记为已读", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        noticeService.delete(userId, id);
        return Result.ok("通知已删除", null);
    }
}
