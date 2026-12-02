package com.edushare.controller;

import com.edushare.common.Result;
import com.edushare.dto.CommentRequest;
import com.edushare.entity.Comment;
import com.edushare.entity.User;
import com.edushare.security.PublicApi;
import com.edushare.security.SessionUtil;
import com.edushare.service.AuthService;
import com.edushare.service.CommentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final AuthService authService;

    @PublicApi
    @GetMapping("/api/resources/{resourceId}/comments")
    public Result<List<Comment>> list(@PathVariable Long resourceId) {
        return Result.ok(commentService.list(resourceId));
    }

    @PostMapping("/api/resources/{resourceId}/comments")
    public Result<Comment> create(@PathVariable Long resourceId,
                                  @Valid @RequestBody CommentRequest request,
                                  HttpSession session) {
        User user = authService.currentUser(session);
        return Result.ok("评论成功", commentService.create(resourceId, request, user));
    }

    @PutMapping("/api/comments/{id}")
    public Result<Void> update(@PathVariable Long id,
                               @Valid @RequestBody CommentRequest request,
                               HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        commentService.update(id, request.content(), userId);
        return Result.ok("评论已更新", null);
    }

    @DeleteMapping("/api/comments/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        commentService.delete(id, userId, SessionUtil.isAdmin(session));
        return Result.ok("评论已删除", null);
    }
}
