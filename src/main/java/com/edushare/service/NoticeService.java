package com.edushare.service;

import com.edushare.entity.Notice;
import com.edushare.mapper.NoticeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NoticeService {

    private final NoticeMapper noticeMapper;

    /** 创建站内通知 */
    public void push(Long userId, String type, String title, String content, Long relatedId) {
        if (userId == null) {
            return;
        }
        Notice notice = new Notice();
        notice.setUserId(userId);
        notice.setType(type);
        notice.setTitle(title);
        notice.setContent(content);
        notice.setRelatedId(relatedId);
        noticeMapper.insert(notice);
    }

    public List<Notice> list(Long userId, Integer limit) {
        int size = limit == null || limit <= 0 ? 50 : Math.min(limit, 200);
        return noticeMapper.listByUser(userId, size);
    }

    public long unreadCount(Long userId) {
        return noticeMapper.countUnread(userId);
    }

    public void markRead(Long userId, Long noticeId) {
        noticeMapper.markRead(noticeId, userId);
    }

    public void markAllRead(Long userId) {
        noticeMapper.markAllRead(userId);
    }

    public void delete(Long userId, Long noticeId) {
        noticeMapper.delete(noticeId, userId);
    }
}
