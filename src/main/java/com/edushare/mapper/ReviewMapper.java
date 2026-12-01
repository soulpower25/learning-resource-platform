package com.edushare.mapper;

import com.edushare.entity.Review;

import java.util.List;

public interface ReviewMapper {

    int insert(Review review);

    List<Review> listByResource(Long resourceId);
}
