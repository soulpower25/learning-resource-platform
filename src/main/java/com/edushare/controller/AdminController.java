package com.edushare.controller;

import com.edushare.common.PageResult;
import com.edushare.common.Result;
import com.edushare.dto.AnnouncementRequest;
import com.edushare.dto.HandleReportRequest;
import com.edushare.dto.ReviewRequest;
import com.edushare.entity.Announcement;
import com.edushare.entity.Report;
import com.edushare.entity.Resource;
import com.edushare.entity.User;
import com.edushare.security.RequireRole;
import com.edushare.security.SessionUtil;
import com.edushare.service.AnnouncementService;
import com.edushare.service.ReportService;
import com.edushare.service.ResourceService;
import com.edushare.service.StatsService;
import com.edushare.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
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

import java.util.Map;

/**
 * 管理后台接口：仅 ADMIN 角色可访问
 */
@RestController
@RequestMapping("/api/admin")
@RequireRole("ADMIN")
@RequiredArgsConstructor
public class AdminController {

    private final StatsService statsService;
    private final UserService userService;
    private final ResourceService resourceService;
    private final ReportService reportService;
    private final AnnouncementService announcementService;

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.ok(statsService.overview());
    }

    // ---------- 用户管理 ----------

    @GetMapping("/users")
    public Result<PageResult<User>> users(@RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) String status,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        return Result.ok(userService.adminList(keyword, status, page, size));
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id,
                                         @RequestParam String status,
                                         HttpSession session) {
        Long adminId = SessionUtil.requireUserId(session);
        userService.updateStatus(adminId, id, status);
        return Result.ok("用户状态已更新", null);
    }

    // ---------- 资源审核 ----------

    @GetMapping("/resources")
    public Result<PageResult<Resource>> resources(@RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String status,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        return Result.ok(resourceService.adminList(keyword, status, page, size));
    }

    @PostMapping("/resources/{id}/review")
    public Result<Resource> review(@PathVariable Long id,
                                   @Valid @RequestBody ReviewRequest request,
                                   HttpSession session) {
        Long adminId = SessionUtil.requireUserId(session);
        return Result.ok("审核完成", resourceService.review(id, request.result(), request.reason(), adminId));
    }

    @PutMapping("/resources/{id}/offline")
    public Result<Void> offline(@PathVariable Long id,
                                @RequestParam(required = false) String reason) {
        resourceService.offline(id, reason);
        return Result.ok("资源已下架", null);
    }

    // ---------- 举报处理 ----------

    @GetMapping("/reports")
    public Result<PageResult<Report>> reports(@RequestParam(required = false) String status,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        return Result.ok(reportService.adminList(status, page, size));
    }

    @PostMapping("/reports/{id}/handle")
    public Result<Report> handleReport(@PathVariable Long id,
                                       @Valid @RequestBody HandleReportRequest request,
                                       HttpSession session) {
        Long adminId = SessionUtil.requireUserId(session);
        return Result.ok("举报已处理", reportService.handle(id, request, adminId));
    }

    // ---------- 公告管理 ----------

    @GetMapping("/announcements")
    public Result<PageResult<Announcement>> announcements(@RequestParam(required = false) String keyword,
                                                          @RequestParam(required = false) String status,
                                                          @RequestParam(defaultValue = "1") int page,
                                                          @RequestParam(defaultValue = "10") int size) {
        return Result.ok(announcementService.adminList(keyword, status, page, size));
    }

    @PostMapping("/announcements")
    public Result<Announcement> createAnnouncement(@Valid @RequestBody AnnouncementRequest request,
                                                   HttpSession session) {
        Long adminId = SessionUtil.requireUserId(session);
        return Result.ok("公告已保存", announcementService.create(request, adminId));
    }

    @PutMapping("/announcements/{id}")
    public Result<Announcement> updateAnnouncement(@PathVariable Long id,
                                                   @Valid @RequestBody AnnouncementRequest request) {
        return Result.ok("公告已更新", announcementService.update(id, request));
    }

    @PostMapping("/announcements/{id}/publish")
    public Result<Announcement> publishAnnouncement(@PathVariable Long id) {
        return Result.ok("公告已发布", announcementService.publish(id));
    }

    @DeleteMapping("/announcements/{id}")
    public Result<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementService.delete(id);
        return Result.ok("公告已删除", null);
    }
}
