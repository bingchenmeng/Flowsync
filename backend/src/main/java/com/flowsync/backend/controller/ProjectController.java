package com.flowsync.backend.controller;

import com.flowsync.backend.common.ApiResponse;
import com.flowsync.backend.entity.Project;
import com.flowsync.backend.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文件功能：提供项目模块 REST 接口，对应需求书 /api/projects。
 *
 * 业务联系：
 * - 前端 project.js 调用本控制器；
 * - Service 校验项目业务并调用 Mapper；
 * - Mapper 读写 project_info，并关联负责人、任务进度；
 * - 所有返回值使用 ApiResponse，保证前端联调结构统一。
 */
@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /** GET /api/projects：所有用户查看项目列表。 */
    @GetMapping
    public ApiResponse<List<Project>> list() {
        return ApiResponse.success(projectService.getProjectList());
    }

    /** POST /api/projects：负责人创建项目，当前负责人由前端传入。 */
    @PostMapping
    public ResponseEntity<ApiResponse<Project>> create(
            @RequestParam(required = false) Long currentUserId,
            @RequestBody Project project) {
        if (project == null) {
            throw new IllegalArgumentException("项目参数不能为空");
        }
        // 需求规则：新项目默认负责人是当前登录用户；只有显式选择负责人时才保留表单值。
        if (project.getOwnerId() == null)
            project.setOwnerId(currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("项目创建成功", projectService.createProject(project)));
    }

    /** PUT /api/projects/{id}：负责人修改项目基础字段。 */
    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody Project project) {
        projectService.updateProject(id, project);
        return ApiResponse.success("项目修改成功", null);
    }

    /** DELETE /api/projects/{id}：删除项目，数据库外键负责保护关联数据。 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ApiResponse.success("项目删除成功", null);
    }
}
