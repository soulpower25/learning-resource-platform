package com.edushare.mapper;

import com.edushare.entity.Notice;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface NoticeMapper {

    int insert(Notice notice);

    List<Notice> listByUser(@Param("userId") Long userId, @Param("limit") int limit);

    long countUnread(Long userId);

    int markRead(@Param("id") Long id, @Param("userId") Long userId);

    int markAllRead(Long userId);

    int delete(@Param("id") Long id, @Param("userId") Long userId);
}
