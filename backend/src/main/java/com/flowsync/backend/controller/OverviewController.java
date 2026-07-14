package com.flowsync.backend.controller;

import com.flowsync.backend.common.ApiResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 文件功能：提供首页总览统计接口，对应需求书 GET /api/overview。
 * 文件联系：Home.vue 调用 overview.js；本控制器通过同一数据源统计 sys_user、project_info、task_info、task_summary；
 * 统计结果不替代业务 Mapper，只负责首页需要的四项全局数量。
 */
@RestController
@RequestMapping("/api/overview")
public class OverviewController {
    private final JdbcTemplate jdbcTemplate;
    public OverviewController(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }

    /** 所有用户看到相同的全局统计数据。 */
    @GetMapping
    public ApiResponse<Map<String, Long>> overview() {
        Map<String, Long> data = Map.of(
                "members", count("sys_user"),
                "projects", count("project_info"),
                "tasks", count("task_info"),
                "summaries", count("task_summary")
        );
        return ApiResponse.success(data);
    }

    private long count(String table) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
    }
}
