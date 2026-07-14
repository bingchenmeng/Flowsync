package com.flowsync.backend.controller;

import com.flowsync.backend.common.ApiResponse;
import com.flowsync.backend.entity.TaskLog;
import com.flowsync.backend.service.TaskLogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文件功能：提供需求书规定的进度记录接口。
 * 文件联系：Progress.vue -> progress.js -> 本控制器 -> TaskLogService -> task_log；
 * 所有用户都可以查看和新增进度，operatorId 由 currentUserId 记录。
 */
@RestController
@RequestMapping("/api/task-logs")
public class TaskLogController {
    private final TaskLogService taskLogService;
    public TaskLogController(TaskLogService taskLogService) { this.taskLogService = taskLogService; }

    /** GET /api/task-logs，可选 taskId 筛选。 */
    @GetMapping
    public ApiResponse<List<TaskLog>> list(@RequestParam(required = false) Long taskId) { return ApiResponse.success(taskLogService.list(taskId)); }

    /** POST /api/task-logs：新增进度记录并自动记录操作人。 */
    @PostMapping
    public ResponseEntity<ApiResponse<TaskLog>> create(@RequestParam(required = false) Long currentUserId, @RequestBody TaskLog log) {
        if (log.getOperatorId() == null) log.setOperatorId(currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("进度记录创建成功", taskLogService.create(log)));
    }
}
