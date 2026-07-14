package com.flowsync.backend.entity;

import java.time.LocalDateTime;

/**
 * 文件功能：承载总结中心展示和保存所需的项目/任务总结数据。
 *
 * 业务联系：
 * - SummaryMapper 查询 task_summary，并关联项目、任务和创建人名称；
 * - SummaryService 负责总结内容的业务校验；
 * - SummaryController 将总结接口提供给 Summary.vue；
 * - taskId 为空时表示项目总结，非空时表示某个任务的总结。
 */
public class Summary {

    private Long id;
    private Long projectId;
    private String projectName;
    private Long taskId;
    private String taskTitle;
    private String summaryType;
    private String content;
    private Long createdBy;
    private String creatorName;
    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public String getTaskTitle() { return taskTitle; }
    public void setTaskTitle(String taskTitle) { this.taskTitle = taskTitle; }
    public String getSummaryType() { return summaryType; }
    public void setSummaryType(String summaryType) { this.summaryType = summaryType; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
