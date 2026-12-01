package com.edushare.mapper;

import com.edushare.entity.Announcement;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AnnouncementMapper {

    List<Announcement> listPublished(@Param("keyword") String keyword,
                                     @Param("offset") int offset,
                                     @Param("limit") int limit);

    long countPublished(@Param("keyword") String keyword);

    List<Announcement> listAdmin(@Param("keyword") String keyword,
                                 @Param("status") String status,
                                 @Param("offset") int offset,
                                 @Param("limit") int limit);

    long countAdmin(@Param("keyword") String keyword, @Param("status") String status);

    Announcement findById(Long id);

    int insert(Announcement announcement);

    int update(Announcement announcement);

    int publish(Long id);

    int incrementView(Long id);

    int deleteById(Long id);
}
