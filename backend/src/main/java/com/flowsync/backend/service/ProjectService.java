package com.flowsync.backend.service;

import com.flowsync.backend.entity.Project;
import com.flowsync.backend.mapper.ProjectMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 文件功能：处理项目模块的查询、新增、修改和删除业务。
 *
 * 业务联系：
 * - ProjectController 接收前端请求并调用本类；
 * - 本类负责校验项目业务数据，再交给 ProjectMapper 操作 project_info；
 * - 查询结果被 Home.vue、Project.vue 和 Progress.vue 使用；
 * - 删除操作受 task_info 外键保护，避免删除仍被任务使用的父项目。
 */
@Service
public class ProjectService {

    private static final List<String> ALLOWED_STATUS = List.of("未开始", "进行中", "已完成");
    private static final List<String> ALLOWED_PRIORITY = List.of("低", "中", "高");

    private final ProjectMapper projectMapper;

    public ProjectService(ProjectMapper projectMapper) {
        this.projectMapper = projectMapper;
    }

    /** 查询项目列表，进度由 Mapper 根据任务最新日志动态计算。 */
    public List<Project> getProjectList() {
        return projectMapper.findAll();
    }

    /**
     * 创建项目。
     * 业务规则：名称必填；未传状态和优先级时使用页面默认值。
     */
    public Project createProject(Project project) {
        validate(project, false);
        if (project.getStatus() == null || project.getStatus().isBlank()) {
            project.setStatus("未开始");
        }
        if (project.getPriority() == null || project.getPriority().isBlank()) {
            project.setPriority("中");
        }
        projectMapper.insert(project);
        return project;
    }

    /** 修改项目基础信息，项目进度不允许从项目表直接覆盖。 */
    public void updateProject(Long id, Project project) {
        project.setId(id);
        validate(project, true);
        if (projectMapper.update(project) == 0) {
            throw new IllegalArgumentException("项目不存在或已经被删除");
        }
    }

    /** 删除项目；若存在任务、总结等关联数据，数据库外键会拒绝删除。 */
    public void deleteProject(Long id) {
        if (id == null || projectMapper.deleteById(id) == 0) {
            throw new IllegalArgumentException("项目不存在或已经被删除");
        }
    }

    private void validate(Project project, boolean requireId) {
        if (project == null || (requireId && project.getId() == null)) {
            throw new IllegalArgumentException("项目参数不能为空");
        }
        if (project.getName() == null || project.getName().isBlank()) {
            throw new IllegalArgumentException("项目名称不能为空");
        }
        if (project.getName().length() > 100) {
            throw new IllegalArgumentException("项目名称不能超过100个字符");
        }
        if (project.getStatus() != null && !project.getStatus().isBlank()
                && !ALLOWED_STATUS.contains(project.getStatus())) {
            throw new IllegalArgumentException("项目状态不合法");
        }
        if (project.getPriority() != null && !project.getPriority().isBlank()
                && !ALLOWED_PRIORITY.contains(project.getPriority())) {
            throw new IllegalArgumentException("项目优先级不合法");
        }
    }
}
