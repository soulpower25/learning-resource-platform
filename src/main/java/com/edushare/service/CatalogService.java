package com.edushare.service;

import com.edushare.entity.Category;
import com.edushare.entity.Tag;
import com.edushare.mapper.CategoryMapper;
import com.edushare.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;

    public List<Category> categories() {
        return categoryMapper.findAll();
    }

    public List<Tag> hotTags(int limit) {
        return tagMapper.listHot(Math.min(Math.max(limit, 1), 50));
    }
}
