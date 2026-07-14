package com.flowsync.backend.dto;

/**
 * 文件功能：封装单任务 AI 建议接口的返回数据。
 *
 * 业务联系：
 * - AiController 返回本对象；
 * - TaskBreakdown.vue 将 suggestion 展示给项目负责人；
 * - 建议只辅助负责人理解任务，不会自动写入 task_info，也不会替负责人做决定。
 */
public class AiTaskSuggestionResponse {

    private String suggestion;

    public AiTaskSuggestionResponse() {
    }

    public AiTaskSuggestionResponse(String suggestion) {
        this.suggestion = suggestion;
    }

    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
}
