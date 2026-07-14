package com.flowsync.backend.dto;

/**
 * 文件功能：承载单任务 AI 建议请求。
 *
 * 业务联系：
 * - TaskBreakdown.vue 在任务已有标题和说明时调用单任务建议；
 * - AiController 接收本 DTO；
 * - QwenService 将项目名称、任务标题和任务说明组织成千问提示词；
 * - 返回文本可以保存到 task_info.ai_suggestion，也可以只作为页面建议展示。
 */
public class AiTaskSuggestionRequest {

    /** AI 建议所属项目名称，用于帮助模型理解业务背景。 */
    private String projectName;

    /** 需要给出建议的任务标题。 */
    private String title;

    /** 任务补充说明，可为空。 */
    private String description;

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
