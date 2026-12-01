package com.edushare.service;

import com.edushare.common.BizException;
import com.edushare.common.PageResult;
import com.edushare.dto.HandleReportRequest;
import com.edushare.dto.ReportRequest;
import com.edushare.entity.Comment;
import com.edushare.entity.Report;
import com.edushare.mapper.CommentMapper;
import com.edushare.mapper.ReportMapper;
import com.edushare.mapper.ResourceMapper;
import com.edushare.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportMapper reportMapper;
    private final ResourceMapper resourceMapper;
    private final CommentMapper commentMapper;
    private final UserMapper userMapper;
    private final ResourceService resourceService;
    private final NoticeService noticeService;

    public Report create(ReportRequest request, Long reporterId) {
        String targetType = request.targetType().trim().toUpperCase();
        if (!"RESOURCE".equals(targetType) && !"COMMENT".equals(targetType) && !"USER".equals(targetType)) {
            throw new BizException("举报对象类型只能是 RESOURCE / COMMENT / USER");
        }
        switch (targetType) {
            case "RESOURCE" -> {
                com.edushare.entity.Resource resource = resourceMapper.findById(request.targetId());
                if (resource == null) {
                    throw BizException.notFound("被举报的内容不存在");
                }
                if (reporterId.equals(resource.getUploaderId())) {
                    throw new BizException("不能举报自己上传的资源");
                }
            }
            case "COMMENT" -> {
                Comment comment = commentMapper.findById(request.targetId());
                if (comment == null) {
                    throw BizException.notFound("被举报的内容不存在");
                }
                if (reporterId.equals(comment.getUserId())) {
                    throw new BizException("不能举报自己的评论");
                }
            }
            default -> {
                if (userMapper.findById(request.targetId()) == null) {
                    throw BizException.notFound("被举报的内容不存在");
                }
                if (reporterId.equals(request.targetId())) {
                    throw new BizException("不能举报自己");
                }
            }
        }
        if (reportMapper.countPendingByTarget(reporterId, targetType, request.targetId()) > 0) {
            throw new BizException("你已举报过该内容，请等待管理员处理");
        }
        Report report = new Report();
        report.setTargetType(targetType);
        report.setTargetId(request.targetId());
        report.setReporterId(reporterId);
        report.setReason(request.reason().trim());
        reportMapper.insert(report);
        return reportMapper.findById(report.getId());
    }

    public List<Report> mine(Long reporterId) {
        return reportMapper.listMine(reporterId);
    }

    public PageResult<Report> adminList(String status, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        long total = reportMapper.countAdmin(status);
        List<Report> list = reportMapper.listAdmin(status, (safePage - 1) * safeSize, safeSize);
        return PageResult.of(total, safePage, safeSize, list);
    }

    @Transactional
    public Report handle(Long id, HandleReportRequest request, Long adminId) {
        Report report = reportMapper.findById(id);
        if (report == null) {
            throw BizException.notFound("举报记录不存在");
        }
        if (!"PENDING".equals(report.getStatus())) {
            throw new BizException("该举报已处理");
        }
        String action = request.action().trim().toUpperCase();
        String result = request.result();
        String status;
        switch (action) {
            case "DELETE_RESOURCE" -> {
                if (!"RESOURCE".equals(report.getTargetType())) {
                    throw new BizException("该举报对象不是资源，无法下架");
                }
                resourceService.offline(report.getTargetId(), "因举报处理被平台下架。");
                status = "HANDLED";
                result = isBlank(result) ? "已下架被举报资源，并通知上传者。" : result;
            }
            case "DELETE_COMMENT" -> {
                if (!"COMMENT".equals(report.getTargetType())) {
                    throw new BizException("该举报对象不是评论，无法删除");
                }
                Comment comment = commentMapper.findById(report.getTargetId());
                if (comment != null) {
                    commentMapper.softDelete(comment.getId());
                    noticeService.push(comment.getUserId(), "REPORT",
                            "你的评论已被删除",
                            "因违反平台规范，你的评论已被管理员删除。", comment.getResourceId());
                }
                status = "HANDLED";
                result = isBlank(result) ? "已删除被举报评论。" : result;
            }
            case "IGNORE" -> {
                status = "IGNORED";
                result = isBlank(result) ? "经核查，举报内容不成立，已忽略。" : result;
            }
            default -> throw new BizException("处理动作只能是 DELETE_RESOURCE / DELETE_COMMENT / IGNORE");
        }
        reportMapper.handle(id, status, result, adminId);
        noticeService.push(report.getReporterId(), "REPORT",
                "你的举报已处理", result, report.getTargetId());
        return reportMapper.findById(id);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
