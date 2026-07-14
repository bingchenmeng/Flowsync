package com.flowsync.backend.controller;

import com.flowsync.backend.common.ApiResponse;
import com.flowsync.backend.entity.Task;
import com.flowsync.backend.service.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文件功能：提供需求书定义的 /api/tasks 任务接口。
 * 文件联系：task.js -> 本控制器 -> TaskService -> TaskMapper -> task_info；
 * 查询结果关联 project_info、sys_user，状态和删除操作仍由业务层处理。
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService taskService;
    public TaskController(TaskService taskService) { this.taskService = taskService; }

    /** GET /api/tasks：可选 projectId 筛选。 */
    @GetMapping
    public ApiResponse<List<Task>> list(@RequestParam(required = false) Long projectId) {
        return ApiResponse.success(projectId == null ? taskService.getTaskList() : taskService.getTasksByProject(projectId));
    }

    /** POST /api/tasks：负责人创建任务；创建人由 currentUserId 业务参数补充。 */
    @PostMapping
    public ResponseEntity<ApiResponse<Task>> create(@RequestParam(required = false) Long currentUserId, @RequestBody Task task) {
        if (task.getCreatorId() == null) task.setCreatorId(currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("任务创建成功", taskService.createTask(task)));
    }

    /** PUT /api/tasks/{id}：负责人编辑任务全部字段。 */
    @PutMapping("/{id}")
    public ApiResponse<Task> update(@PathVariable Long id, @RequestBody Task task) {
        return ApiResponse.success("任务修改成功", taskService.updateTask(id, task));
    }

    /** PUT /api/tasks/{id}/status：成员或负责人更新任务状态。 */
    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @RequestBody Task task) {
        taskService.updateStatus(id, task.getStatus());
        return ApiResponse.success("任务状态更新成功", null);
    }

    /** DELETE /api/tasks/{id}：负责人删除任务，外键保护历史记录。 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ApiResponse.success("任务删除成功", null);
    }
}
