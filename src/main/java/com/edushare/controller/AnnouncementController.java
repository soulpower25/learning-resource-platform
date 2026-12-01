package com.edushare.controller;

import com.edushare.common.PageResult;
import com.edushare.common.Result;
import com.edushare.entity.Announcement;
import com.edushare.security.PublicApi;
import com.edushare.security.SessionUtil;
import com.edushare.service.AnnouncementService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @PublicApi
    @GetMapping
    public Result<PageResult<Announcement>> list(@RequestParam(required = false) String keyword,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        return Result.ok(announcementService.publicList(keyword, page, size));
    }

    @PublicApi
    @GetMapping("/{id}")
    public Result<Announcement> detail(@PathVariable Long id, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return Result.ok(announcementService.detail(id, SessionUtil.isAdmin(session)));
    }
}
