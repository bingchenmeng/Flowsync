package com.flowsync.backend.dto;

/**
 * 文件功能：表示一条 AI 生成的任务草稿。
 *
 * 业务联系：
 * - AiService 将千问 JSON 解析为本对象；
 * - 前端展示后可以修改负责人并勾选；
 * - 导入时转换为 Task 写入 task_info。
 */
public class AiTaskPlanItem {
    private String title;
    private String description;
    private String priority;
    private Integer suggestedDays;
    private Long assigneeId;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public Integer getSuggestedDays() { return suggestedDays; }
    public void setSuggestedDays(Integer suggestedDays) { this.suggestedDays = suggestedDays; }
    public Long getAssigneeId() { return assigneeId; }
    public void setAssigneeId(Long assigneeId) { this.assigneeId = assigneeId; }
}
