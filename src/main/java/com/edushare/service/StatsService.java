package com.edushare.service;

import com.edushare.mapper.ReportMapper;
import com.edushare.mapper.ResourceMapper;
import com.edushare.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final ResourceMapper resourceMapper;
    private final UserMapper userMapper;
    private final ReportMapper reportMapper;

    public Map<String, Object> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalResources", resourceMapper.countAll());
        data.put("todayResources", resourceMapper.countToday());
        data.put("pendingResources", resourceMapper.countByStatus("PENDING"));
        data.put("approvedResources", resourceMapper.countByStatus("APPROVED"));
        data.put("totalUsers", userMapper.countAll());
        data.put("pendingReports", reportMapper.countAdmin("PENDING"));
        data.put("categoryStats", resourceMapper.categoryStats());
        return data;
    }
}
