package com.flowsync.backend.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 文件功能：提供一个只读的数据库健康检查接口。
 *
 * 业务作用：
 * 1. 验证 FlowSync 后端是否能够连接本机 3306 端口上的 flowsync 数据库；
 * 2. 为后续接入项目表、任务表前提供明确的数据库连通性检查；
 * 3. 通过 SELECT 1 检查连接，不读取或修改任何业务数据。
 *
 * 文件联系：
 * - application.properties 提供 localhost:3306 的数据库地址、用户名和环境变量密码；
 * - Spring Boot 根据这些配置创建数据源和 JdbcTemplate；
 * - 本控制器调用 JdbcTemplate 执行测试 SQL；
 * - 后续正式业务接口应由 Controller 调用 Service，再由 Service 调用 Mapper，
 *   本文件仅用于基础设施验证，不承担项目业务逻辑。
 */
@RestController
@RequestMapping("/database")
public class DatabaseTestController {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseTestController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 数据库连接测试接口。
     *
     * 请求：GET /database/test
     * 返回：数据库执行 SELECT 1 后得到的结果。
     */
    @GetMapping("/test")
    public String testConnection() {
        Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
        return "数据库连接成功，查询结果：" + result;
    }
}
