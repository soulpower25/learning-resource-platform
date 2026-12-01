package com.edushare.mapper;

import com.edushare.entity.Category;

import java.util.List;

public interface CategoryMapper {

    List<Category> findAll();

    Category findById(Long id);
}
