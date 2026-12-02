package com.edushare.mapper;

import com.edushare.entity.Comment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CommentMapper {

    List<Comment> listByResource(Long resourceId);

    Comment findById(Long id);

    int insert(Comment comment);

    int updateContent(@Param("id") Long id, @Param("content") String content);

    int softDelete(Long id);

    long countByResource(Long resourceId);
}
