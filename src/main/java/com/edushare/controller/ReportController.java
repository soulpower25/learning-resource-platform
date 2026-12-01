package com.edushare.controller;

import com.edushare.common.Result;
import com.edushare.dto.ReportRequest;
import com.edushare.entity.Report;
import com.edushare.security.SessionUtil;
import com.edushare.service.ReportService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping
    public Result<Report> create(@Valid @RequestBody ReportRequest request, HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        return Result.ok("举报已提交", reportService.create(request, userId));
    }

    @GetMapping("/mine")
    public Result<List<Report>> mine(HttpSession session) {
        Long userId = SessionUtil.requireUserId(session);
        return Result.ok(reportService.mine(userId));
    }
}
