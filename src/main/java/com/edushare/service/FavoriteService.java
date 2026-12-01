package com.edushare.service;

import com.edushare.common.BizException;
import com.edushare.entity.Resource;
import com.edushare.mapper.FavoriteMapper;
import com.edushare.mapper.ResourceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final ResourceMapper resourceMapper;

    public void add(Long userId, Long resourceId) {
        Resource resource = resourceMapper.findById(resourceId);
        if (resource == null || !"APPROVED".equals(resource.getStatus())) {
            throw BizException.notFound("资源不存在或尚未发布");
        }
        if (favoriteMapper.count(userId, resourceId) == 0) {
            favoriteMapper.insert(userId, resourceId);
        }
    }

    public void remove(Long userId, Long resourceId) {
        favoriteMapper.delete(userId, resourceId);
    }

    public List<Resource> list(Long userId) {
        return favoriteMapper.listByUser(userId);
    }

    public long count(Long resourceId) {
        return favoriteMapper.countByResource(resourceId);
    }

    public boolean isFavorited(Long userId, Long resourceId) {
        return userId != null && favoriteMapper.count(userId, resourceId) > 0;
    }
}
