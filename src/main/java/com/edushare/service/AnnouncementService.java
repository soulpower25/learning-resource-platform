package com.edushare.service;

import com.edushare.common.BizException;
import com.edushare.common.PageResult;
import com.edushare.dto.AnnouncementRequest;
import com.edushare.entity.Announcement;
import com.edushare.entity.User;
import com.edushare.mapper.AnnouncementMapper;
import com.edushare.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 公告：支持草稿保存、发布、删除与浏览量统计
 */
@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementMapper announcementMapper;
    private final UserMapper userMapper;
    private final NoticeService noticeService;

    public PageResult<Announcement> publicList(String keyword, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 50);
        long total = announcementMapper.countPublished(keyword);
        List<Announcement> list = announcementMapper.listPublished(
                keyword, (safePage - 1) * safeSize, safeSize);
        return PageResult.of(total, safePage, safeSize, list);
    }

    public Announcement detail(Long id, boolean admin) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw BizException.notFound("公告不存在");
        }
        if (!"PUBLISHED".equals(announcement.getStatus()) && !admin) {
            throw BizException.notFound("公告不存在或尚未发布");
        }
        if ("PUBLISHED".equals(announcement.getStatus())) {
            announcementMapper.incrementView(id);
            announcement.setViews(announcement.getViews() + 1);
        }
        return announcement;
    }

    public PageResult<Announcement> adminList(String keyword, String status, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        long total = announcementMapper.countAdmin(keyword, status);
        List<Announcement> list = announcementMapper.listAdmin(
                keyword, status, (safePage - 1) * safeSize, safeSize);
        return PageResult.of(total, safePage, safeSize, list);
    }

    @Transactional
    public Announcement create(AnnouncementRequest request, Long authorId) {
        String status = "PUBLISHED".equalsIgnoreCase(request.status()) ? "PUBLISHED" : "DRAFT";
        Announcement announcement = new Announcement();
        announcement.setTitle(request.title().trim());
        announcement.setContent(request.content());
        announcement.setAuthorId(authorId);
        announcement.setStatus(status);
        announcementMapper.insert(announcement);
        if ("PUBLISHED".equals(status)) {
            notifyAll(announcement);
        }
        return announcementMapper.findById(announcement.getId());
    }

    @Transactional
    public Announcement update(Long id, AnnouncementRequest request) {
        Announcement existing = announcementMapper.findById(id);
        if (existing == null) {
            throw BizException.notFound("公告不存在");
        }
        boolean wasPublished = "PUBLISHED".equals(existing.getStatus());
        String status = "PUBLISHED".equalsIgnoreCase(request.status()) ? "PUBLISHED" : "DRAFT";
        Announcement announcement = new Announcement();
        announcement.setId(id);
        announcement.setTitle(request.title().trim());
        announcement.setContent(request.content());
        announcement.setStatus(status);
        announcementMapper.update(announcement);
        if (!wasPublished && "PUBLISHED".equals(status)) {
            notifyAll(announcementMapper.findById(id));
        }
        return announcementMapper.findById(id);
    }

    @Transactional
    public Announcement publish(Long id) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw BizException.notFound("公告不存在");
        }
        boolean wasPublished = "PUBLISHED".equals(announcement.getStatus());
        announcementMapper.publish(id);
        if (!wasPublished) {
            notifyAll(announcement);
        }
        return announcementMapper.findById(id);
    }

    public void delete(Long id) {
        if (announcementMapper.findById(id) == null) {
            throw BizException.notFound("公告不存在");
        }
        announcementMapper.deleteById(id);
    }

    private void notifyAll(Announcement announcement) {
        List<User> users = userMapper.list(null, "ACTIVE", 0, 2000);
        for (User user : users) {
            noticeService.push(user.getId(), "ANNOUNCEMENT",
                    "平台公告：" + announcement.getTitle(),
                    announcement.getContent(), announcement.getId());
        }
    }
}
