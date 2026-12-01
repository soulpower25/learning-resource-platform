package com.edushare.mapper;

import com.edushare.entity.Tag;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TagMapper {

    Tag findByName(String name);

    int insert(Tag tag);

    List<Tag> listByResourceId(Long resourceId);

    List<Tag> listHot(@Param("limit") int limit);
}
