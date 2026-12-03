package com.edushare.service;

import com.edushare.common.BizException;
import com.edushare.common.PageResult;
import com.edushare.dto.ResourceRequest;
import com.edushare.entity.Resource;
import com.edushare.entity.Review;
import com.edushare.entity.Tag;
import com.edushare.mapper.CategoryMapper;
import com.edushare.mapper.CommentMapper;
import com.edushare.mapper.FavoriteMapper;
import com.edushare.mapper.FollowMapper;
import com.edushare.mapper.ResourceMapper;
import com.edushare.mapper.ResourceTagMapper;
import com.edushare.mapper.ReviewMapper;
import com.edushare.mapper.TagMapper;
import com.edushare.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ResourceService {

    private final ResourceMapper resourceMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final ResourceTagMapper resourceTagMapper;
    private final FavoriteMapper favoriteMapper;
    private final CommentMapper commentMapper;
    private final ReviewMapper reviewMapper;
    private final UserMapper userMapper;
    private final FollowMapper followMapper;
    private final NoticeService noticeService;

    public PageResult<Resource> list(String keyword, Long categoryId, String type, String sort, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 50);
        long total = resourceMapper.countApproved(keyword, categoryId, type);
        List<Resource> list = resourceMapper.listApproved(
                keyword, categoryId, type, sort, (safePage - 1) * safeSize, safeSize);
        return PageResult.of(total, safePage, safeSize, list);
    }

    public Resource detail(Long id, Long viewerId, boolean admin) {
        Resource resource = resourceMapper.findById(id);
        if (resource == null) {
            throw BizException.notFound("资源不存在");
        }
        boolean owner = viewerId != null && viewerId.equals(resource.getUploaderId());
        if (!"APPROVED".equals(resource.getStatus()) && !owner && !admin) {
            throw BizException.notFound("资源不存在或尚未发布");
        }
        if ("APPROVED".equals(resource.getStatus())) {
            resourceMapper.incrementView(id);
            resource.setViewCount(resource.getViewCount() + 1);
        }
        resource.setTags(tagMapper.listByResourceId(id));
        resource.setCommentCount(commentMapper.countByResource(id));
        resource.setFavorited(viewerId != null && favoriteMapper.count(viewerId, id) > 0);
        return resource;
    }

    @Transactional
    public Resource create(ResourceRequest request, Long userId) {
        boolean submit = Boolean.TRUE.equals(request.submit());
        if (submit) {
            validateForSubmit(request);
        }
        Long categoryId = request.categoryId() == null ? 1L : request.categoryId();
        if (categoryMapper.findById(categoryId) == null) {
            throw new BizException("资源分类不存在");
        }
        Resource resource = new Resource();
        resource.setTitle(blankToDefault(request.title(), "未命名草稿"));
        resource.setDescription(request.description());
        resource.setCategoryId(categoryId);
        resource.setType(blankToDefault(request.type(), "文档"));
        resource.setFileName(request.fileName());
        resource.setFileUrl(request.fileUrl());
        resource.setFileSize(request.fileSize() == null ? 0L : request.fileSize());
        resource.setCoverUrl(request.coverUrl());
        resource.setUploaderId(userId);
        resource.setStatus(submit ? "PENDING" : "DRAFT");
        resource.setLastSavedAt(submit ? null : LocalDateTime.now());
        resourceMapper.insert(resource);
        saveTags(resource.getId(), request.tags());
        return resourceMapper.findById(resource.getId());
    }

    @Transactional
    public Resource update(Long id, ResourceRequest request, Long userId) {
        Resource resource = findOwned(id, userId);
        if (!"DRAFT".equals(resource.getStatus()) && !"REJECTED".equals(resource.getStatus())
                && !"APPROVED".equals(resource.getStatus())) {
            throw new BizException("仅草稿、已驳回或已发布的资源可以编辑");
        }
        boolean submit = Boolean.TRUE.equals(request.submit());
        if (submit) {
            validateForSubmit(request);
        }
        Resource patch = new Resource();
        patch.setId(id);
        patch.setTitle(request.title());
        patch.setDescription(request.description());
        patch.setCategoryId(request.categoryId());
        patch.setType(request.type());
        patch.setFileName(request.fileName());
        patch.setFileUrl(request.fileUrl());
        patch.setFileSize(request.fileSize());
        patch.setCoverUrl(request.coverUrl());
        resourceMapper.update(patch);
        if (request.tags() != null) {
            saveTags(id, request.tags());
        }
        if (submit) {
            resourceMapper.updateStatus(id, "PENDING", null);
        } else {
            resourceMapper.updateStatus(id, "DRAFT", null);
            resourceMapper.touchDraft(id);
        }
        return resourceMapper.findById(id);
    }

    @Transactional
    public Resource saveDraft(Long id, ResourceRequest request, Long userId) {
        Resource resource = findOwned(id, userId);
        if (!"DRAFT".equals(resource.getStatus()) && !"REJECTED".equals(resource.getStatus())
                && !"APPROVED".equals(resource.getStatus())) {
            throw new BizException("仅草稿、已驳回或已发布的资源可以保存草稿");
        }
        Resource patch = new Resource();
        patch.setId(id);
        patch.setTitle(request.title());
        patch.setDescription(request.description());
        patch.setCategoryId(request.categoryId());
        patch.setType(request.type());
        patch.setFileName(request.fileName());
        patch.setFileUrl(request.fileUrl());
        patch.setFileSize(request.fileSize());
        patch.setCoverUrl(request.coverUrl());
        resourceMapper.update(patch);
        if (request.tags() != null) {
            saveTags(id, request.tags());
        }
        if ("REJECTED".equals(resource.getStatus())) {
            resourceMapper.updateStatus(id, "DRAFT", null);
        }
        resourceMapper.touchDraft(id);
        return resourceMapper.findById(id);
    }

    public Resource submit(Long id, Long userId) {
        Resource resource = findOwned(id, userId);
        if (!"DRAFT".equals(resource.getStatus()) && !"REJECTED".equals(resource.getStatus())) {
            throw new BizException("当前状态不可提交审核");
        }
        if (isBlank(resource.getTitle()) || isBlank(resource.getDescription())
                || resource.getCategoryId() == null || isBlank(resource.getType())) {
            throw new BizException("请完善资源名称、描述、分类与类型后再提交");
        }
        resourceMapper.updateStatus(id, "PENDING", null);
        return resourceMapper.findById(id);
    }

    public Resource withdraw(Long id, Long userId) {
        Resource resource = findOwned(id, userId);
        if (!"PENDING".equals(resource.getStatus())) {
            throw new BizException("只有待审核的资源可以撤回");
        }
        resourceMapper.updateStatus(id, "DRAFT", null);
        return resourceMapper.findById(id);
    }

    public void delete(Long id, Long operatorId, boolean admin) {
        Resource resource = resourceMapper.findById(id);
        if (resource == null) {
            throw BizException.notFound("资源不存在");
        }
        if (!admin) {
            if (!resource.getUploaderId().equals(operatorId)) {
                throw BizException.forbidden("只能删除自己上传的资源");
            }
            if ("PENDING".equals(resource.getStatus())) {
                throw new BizException("审核中的资源暂不可删除");
            }
        }
        resourceMapper.deleteById(id);
    }

    public PageResult<Resource> mine(Long userId, String status, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 50);
        long total = resourceMapper.countByUploader(userId, status);
        List<Resource> list = resourceMapper.listByUploader(
                userId, status, (safePage - 1) * safeSize, safeSize);
        return PageResult.of(total, safePage, safeSize, list);
    }

    public PageResult<Resource> adminList(String keyword, String status, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        long total = resourceMapper.countAdmin(keyword, status);
        List<Resource> list = resourceMapper.listAdmin(
                keyword, status, (safePage - 1) * safeSize, safeSize);
        return PageResult.of(total, safePage, safeSize, list);
    }

    @Transactional
    public Resource review(Long id, String result, String reason, Long adminId) {
        Resource resource = resourceMapper.findById(id);
        if (resource == null) {
            throw BizException.notFound("资源不存在");
        }
        if (!"PENDING".equals(resource.getStatus())) {
            throw new BizException("该资源当前不在待审核状态");
        }
        String decision = result == null ? "" : result.trim().toUpperCase();
        String finalReason = reason;
        if ("APPROVED".equals(decision)) {
            resourceMapper.markPublished(id);
            finalReason = isBlank(reason) ? "审核通过" : reason;
            userMapper.addPoints(resource.getUploaderId(), 20);
            noticeService.push(resource.getUploaderId(), "REVIEW",
                    "你的资源《" + resource.getTitle() + "》已通过审核",
                    "资源已发布到平台，快去看看吧。", id);
            // 通知关注该用户的人：有新资源发布
            String uploaderName = userMapper.findById(resource.getUploaderId()).getNickname();
            for (com.edushare.entity.User follower : followMapper.listFollowers(resource.getUploaderId())) {
                noticeService.push(follower.getId(), "FOLLOW",
                        "你关注的 " + uploaderName + " 发布了新资源",
                        "《" + resource.getTitle() + "》已通过审核，点击查看。", id);
            }
        } else if ("REJECTED".equals(decision)) {
            if (isBlank(finalReason)) {
                finalReason = "内容不符合平台规范，请修改后重新提交。";
            }
            resourceMapper.updateStatus(id, "REJECTED", finalReason);
            noticeService.push(resource.getUploaderId(), "REVIEW",
                    "你的资源《" + resource.getTitle() + "》未通过审核",
                    "驳回原因：" + finalReason, id);
        } else {
            throw new BizException("审核结果只能是 APPROVED 或 REJECTED");
        }

        Review review = new Review();
        review.setResourceId(id);
        review.setAdminId(adminId);
        review.setResult(decision);
        review.setReason(finalReason);
        reviewMapper.insert(review);
        return resourceMapper.findById(id);
    }

    public void offline(Long id, String reason) {
        Resource resource = resourceMapper.findById(id);
        if (resource == null) {
            throw BizException.notFound("资源不存在");
        }
        String finalReason = isBlank(reason) ? "内容违规，已被平台下架。" : reason;
        resourceMapper.updateStatus(id, "OFFLINE", finalReason);
        noticeService.push(resource.getUploaderId(), "REPORT",
                "你的资源《" + resource.getTitle() + "》已被下架", finalReason, id);
    }

    public List<Review> reviews(Long resourceId) {
        return reviewMapper.listByResource(resourceId);
    }

    public Map<String, Object> stats() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalResources", resourceMapper.countByStatus("APPROVED"));
        data.put("totalViews", resourceMapper.sumViewsApproved());
        data.put("totalDownloads", resourceMapper.sumDownloadsApproved());
        data.put("uploaderCount", resourceMapper.countUploadersApproved());
        data.put("weekResources", resourceMapper.countRecentApproved());
        return data;
    }

    public Map<String, Object> download(Long id, Long viewerId, boolean admin) {
        Resource resource = resourceMapper.findById(id);
        if (resource == null) {
            throw BizException.notFound("资源不存在");
        }
        boolean owner = viewerId != null && viewerId.equals(resource.getUploaderId());
        if (!"APPROVED".equals(resource.getStatus()) && !owner && !admin) {
            throw BizException.notFound("资源不存在或尚未发布");
        }
        resourceMapper.incrementDownload(id);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("resourceId", resource.getId());
        data.put("title", resource.getTitle());
        data.put("fileName", resource.getFileName());
        data.put("fileUrl", resource.getFileUrl());
        data.put("fileSize", resource.getFileSize());
        data.put("downloadCount", resource.getDownloadCount() + 1);
        return data;
    }

    private Resource findOwned(Long id, Long userId) {
        Resource resource = resourceMapper.findById(id);
        if (resource == null) {
            throw BizException.notFound("资源不存在");
        }
        if (!resource.getUploaderId().equals(userId)) {
            throw BizException.forbidden("只能操作自己上传的资源");
        }
        return resource;
    }

    private void validateForSubmit(ResourceRequest request) {
        if (isBlank(request.title())) {
            throw new BizException("请填写资源名称");
        }
        if (request.title().trim().length() > 150) {
            throw new BizException("资源名称最多 150 个字符");
        }
        if (isBlank(request.description())) {
            throw new BizException("请填写资源描述");
        }
        if (request.categoryId() == null) {
            throw new BizException("请选择资源分类");
        }
        if (isBlank(request.type())) {
            throw new BizException("请选择资源类型");
        }
    }

    private void saveTags(Long resourceId, String tags) {
        if (tags == null) {
            return;
        }
        resourceTagMapper.deleteByResourceId(resourceId);
        Set<String> names = new LinkedHashSet<>();
        for (String raw : tags.split("[,，]")) {
            String name = raw.trim();
            if (!name.isEmpty() && name.length() <= 50) {
                names.add(name);
            }
            if (names.size() >= 8) {
                break;
            }
        }
        for (String name : names) {
            Tag tag = tagMapper.findByName(name);
            if (tag == null) {
                tag = new Tag();
                tag.setName(name);
                tagMapper.insert(tag);
            }
            resourceTagMapper.insert(resourceId, tag.getId());
        }
    }

    private String blankToDefault(String value, String defaultValue) {
        return isBlank(value) ? defaultValue : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
