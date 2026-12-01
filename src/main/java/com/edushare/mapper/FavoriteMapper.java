package com.edushare.mapper;

import com.edushare.entity.Resource;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface FavoriteMapper {

    int count(@Param("userId") Long userId, @Param("resourceId") Long resourceId);

    int insert(@Param("userId") Long userId, @Param("resourceId") Long resourceId);

    int delete(@Param("userId") Long userId, @Param("resourceId") Long resourceId);

    List<Resource> listByUser(Long userId);

    long countByResource(Long resourceId);

    long countByUser(Long userId);
}
