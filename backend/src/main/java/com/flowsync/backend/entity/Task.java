package com.flowsync.backend.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 文件功能：承载任务管理页面需要的任务数据。
 *
 * 业务联系：
 * - TaskMapper 从 task_info 查询任务，并关联 project_info、sys_user 补充项目名称和负责人姓名；
 * - TaskService 负责组织任务查询、新增、状态修改和删除业务；
 * - TaskController 将任务业务提供给 Vue 的 Task.vue 和 TaskBreakdown.vue；
 * - 前端 task.js 负责调用本模块接口。
 *
 * 说明：
 * - projectName、assigneeName、creatorName 是关联查询得到的展示字段；
 * - aiSuggestion 保留数据库中的 AI 建议，后续可接入智能拆解功能；
 * - password 等用户敏感字段不会通过任务查询返回。
 */
public class Task {

    private Long id;
    private Long projectId;
    private Long parentId;
    private String title;
    private String description;
    private Long assigneeId;
    private String assigneeName;
    private Long creatorId;
    private String creatorName;
    private String projectName;
    private String status;
    private String priority;
    private LocalDate dueDate;
    private String aiSuggestion;
    private LocalDateTime createTime;

    public Task() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getAssigneeId() { return assigneeId; }
    public void setAssigneeId(Long assigneeId) { this.assigneeId = assigneeId; }
    public String getAssigneeName() { return assigneeName; }
    public void setAssigneeName(String assigneeName) { this.assigneeName = assigneeName; }
    public Long getCreatorId() { return creatorId; }
    public void setCreatorId(Long creatorId) { this.creatorId = creatorId; }
    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public String getAiSuggestion() { return aiSuggestion; }
    public void setAiSuggestion(String aiSuggestion) { this.aiSuggestion = aiSuggestion; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
