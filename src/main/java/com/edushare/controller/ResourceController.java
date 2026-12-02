package com.edushare.controller;

import com.edushare.common.PageResult;
import com.edushare.common.Result;
import com.edushare.dto.ResourceRequest;
import com.edushare.entity.Resource;
import com.edushare.entity.Review;
import com.edushare.security.PublicApi;
import com.edushare.security.SessionUtil;
import com.edushare.service.ResourceService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
public class ResourceController {

    private final ResourceService resourceService;

    @PublicApi
    @GetMapping
    public Result<PageResult<Resource>> list(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Long categoryId,
                                            @RequestParam(required = false) String type,
                                            @RequestParam(defaultValue = "latest") String sort,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "9") int size) {
        return Result.ok(resourceService.list(keyword, categoryId, type, sort, page, size));
    }

    @PublicApi
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.ok(resourceService.stats());
    }

    @PublicApi
    @GetMapping("/{id}")
    public Result<Resource> detail(@PathVariable Long id, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return Result.ok(resourceService.detail(id, SessionUtil.userId(session), SessionUtil.isAdmin(session)));
    }

    @PublicApi
    @GetMapping("/{id}/reviews")
    public Result<List<Review>> reviews(@PathVariable Long id) {
        return Result.ok(resourceService.reviews(id));
    }

    @PostMapping
    public Result<Resource> create(@RequestBody ResourceRequest request, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        return Result.ok("资源已保存", resourceService.create(request, userId));
    }

    @PutMapping("/{id}")
    public Result<Resource> update(@PathVariable Long id,
                                   @RequestBody ResourceRequest request,
                                   HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        return Result.ok("资源已更新", resourceService.update(id, request, userId));
    }

    @PostMapping("/{id}/draft")
    public Result<Resource> saveDraft(@PathVariable Long id,
                                      @RequestBody ResourceRequest request,
                                      HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        return Result.ok("草稿已保存", resourceService.saveDraft(id, request, userId));
    }

    @PostMapping("/{id}/submit")
    public Result<Resource> submit(@PathVariable Long id, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        return Result.ok("已提交审核", resourceService.submit(id, userId));
    }

    @PostMapping("/{id}/withdraw")
    public Result<Resource> withdraw(@PathVariable Long id, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        return Result.ok("已撤回，资源已转为草稿", resourceService.withdraw(id, userId));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        resourceService.delete(id, userId, SessionUtil.isAdmin(session));
        return Result.ok("资源已删除", null);
    }

    @GetMapping("/mine")
    public Result<PageResult<Resource>> mine(@RequestParam(required = false) String status,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        return Result.ok(resourceService.mine(userId, status, page, size));
    }

    @PostMapping("/{id}/download")
    public Result<Map<String, Object>> download(@PathVariable Long id, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        return Result.ok("开始下载", resourceService.download(id, userId, SessionUtil.isAdmin(session)));
    }
}
