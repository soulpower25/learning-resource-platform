package com.edushare.service;

import com.edushare.common.BizException;
import com.edushare.dto.CommentRequest;
import com.edushare.entity.Comment;
import com.edushare.entity.Resource;
import com.edushare.entity.User;
import com.edushare.mapper.CommentMapper;
import com.edushare.mapper.ResourceMapper;
import com.edushare.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentMapper commentMapper;
    private final ResourceMapper resourceMapper;
    private final UserMapper userMapper;
    private final NoticeService noticeService;

    public List<Comment> list(Long resourceId) {
        return commentMapper.listByResource(resourceId);
    }

    public Comment create(Long resourceId, CommentRequest request, User user) {
        Resource resource = resourceMapper.findById(resourceId);
        if (resource == null || !"APPROVED".equals(resource.getStatus())) {
            throw BizException.notFound("资源不存在或尚未发布");
        }
        Long parentId = request.parentId();
        Comment parent = null;
        if (parentId != null) {
            parent = commentMapper.findById(parentId);
            if (parent == null || !"VISIBLE".equals(parent.getStatus())
                    || !resourceId.equals(parent.getResourceId())) {
                throw new BizException("回复的评论不存在");
            }
        }

        Comment comment = new Comment();
        comment.setResourceId(resourceId);
        comment.setUserId(user.getId());
        comment.setParentId(parentId);
        comment.setContent(request.content().trim());
        commentMapper.insert(comment);

        if (!resource.getUploaderId().equals(user.getId())) {
            noticeService.push(resource.getUploaderId(), "COMMENT",
                    user.getNickname() + " 评论了你的资源",
                    "《" + resource.getTitle() + "》：" + truncate(comment.getContent()),
                    resourceId);
        }
        if (parent != null && !parent.getUserId().equals(user.getId())
                && !parent.getUserId().equals(resource.getUploaderId())) {
            noticeService.push(parent.getUserId(), "COMMENT",
                    user.getNickname() + " 回复了你的评论",
                    truncate(comment.getContent()), resourceId);
        }

        Comment saved = commentMapper.findById(comment.getId());
        saved.setNickname(user.getNickname());
        saved.setAvatar(user.getAvatar());
        saved.setReplyToNickname(parent == null ? null : userMapper.findById(parent.getUserId()).getNickname());
        return saved;
    }

    public void update(Long commentId, String content, Long userId) {
        Comment comment = commentMapper.findById(commentId);
        if (comment == null || !"VISIBLE".equals(comment.getStatus())) {
            throw BizException.notFound("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw BizException.forbidden("只能修改自己的评论");
        }
        String text = content == null ? "" : content.trim();
        if (text.isEmpty()) {
            throw new BizException("评论内容不能为空");
        }
        if (text.length() > 1000) {
            throw new BizException("评论最多 1000 个字符");
        }
        commentMapper.updateContent(commentId, text);
    }

    public void delete(Long commentId, Long operatorId, boolean admin) {
        Comment comment = commentMapper.findById(commentId);
        if (comment == null) {
            throw BizException.notFound("评论不存在");
        }
        if (!admin && !comment.getUserId().equals(operatorId)) {
            throw BizException.forbidden("只能删除自己的评论");
        }
        commentMapper.softDelete(commentId);
    }

    private String truncate(String content) {
        return content.length() > 80 ? content.substring(0, 80) + "…" : content;
    }
}
