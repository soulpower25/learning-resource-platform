package com.edushare.mapper;

import com.edushare.entity.Report;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ReportMapper {

    int insert(Report report);

    Report findById(Long id);

    List<Report> listMine(@Param("reporterId") Long reporterId);

    List<Report> listAdmin(@Param("status") String status,
                           @Param("offset") int offset,
                           @Param("limit") int limit);

    long countAdmin(@Param("status") String status);

    int countPendingByTarget(@Param("reporterId") Long reporterId,
                             @Param("targetType") String targetType,
                             @Param("targetId") Long targetId);

    int handle(@Param("id") Long id,
               @Param("status") String status,
               @Param("handleResult") String handleResult,
               @Param("handlerId") Long handlerId);
}
