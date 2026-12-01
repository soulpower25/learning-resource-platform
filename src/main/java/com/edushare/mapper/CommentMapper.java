package com.edushare.mapper;

import com.edushare.entity.Comment;

import java.util.List;

public interface CommentMapper {

    List<Comment> listByResource(Long resourceId);

    Comment findById(Long id);

    int insert(Comment comment);

    int softDelete(Long id);

    long countByResource(Long resourceId);
}
