package com.edushare.mapper;

import com.edushare.entity.Resource;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface ResourceMapper {

    List<Resource> listApproved(@Param("keyword") String keyword,
                                @Param("categoryId") Long categoryId,
                                @Param("type") String type,
                                @Param("sort") String sort,
                                @Param("offset") int offset,
                                @Param("limit") int limit);

    long countApproved(@Param("keyword") String keyword,
                       @Param("categoryId") Long categoryId,
                       @Param("type") String type);

    List<Resource> listByUploader(@Param("uploaderId") Long uploaderId,
                                 @Param("status") String status,
                                 @Param("offset") int offset,
                                 @Param("limit") int limit);

    long countByUploader(@Param("uploaderId") Long uploaderId, @Param("status") String status);

    List<Resource> listAdmin(@Param("keyword") String keyword,
                             @Param("status") String status,
                             @Param("offset") int offset,
                             @Param("limit") int limit);

    long countAdmin(@Param("keyword") String keyword, @Param("status") String status);

    Resource findById(Long id);

    int insert(Resource resource);

    int update(Resource resource);

    int updateStatus(@Param("id") Long id,
                     @Param("status") String status,
                     @Param("rejectReason") String rejectReason);

    int markPublished(Long id);

    int incrementView(Long id);

    int incrementDownload(Long id);

    int touchDraft(Long id);

    int deleteById(Long id);

    long countAll();

    long countToday();

    long countByStatus(String status);

    List<Map<String, Object>> categoryStats();

    long sumViewsApproved();

    long sumDownloadsApproved();

    long countUploadersApproved();

    long countRecentApproved();
}
