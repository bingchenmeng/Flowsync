package com.flowsync.backend.dto;

/**
 * 文件功能：承载 AI 任务拆解请求。
 *
 * 业务联系：
 * - TaskBreakdown.vue 提交项目、目标和补充说明；
 * - AiController 接收本对象；
 * - AiService 将这些字段和成员名单组合成千问提示词；
 * - 本对象只描述请求，不直接写入 task_info。
 */
public class AiTaskPlanRequest {
    private Long projectId;
    private Long operatorId;
    private String projectName;
    private String goal;
    private String description;

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public Long getOperatorId() { return operatorId; }
    public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
