package com.edushare.mapper;

import org.apache.ibatis.annotations.Param;

public interface ResourceTagMapper {

    int insert(@Param("resourceId") Long resourceId, @Param("tagId") Long tagId);

    int deleteByResourceId(Long resourceId);
}
