package com.flowsync.backend.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * 文件功能：统一承载 AI 任务拆解结果。
 *
 * 业务联系：
 * - AiController 返回 summary 和 items；
 * - TaskBreakdown.vue 展示草稿；
 * - 用户确认后才调用导入接口，体现“AI 只给建议”。
 */
public class AiTaskPlanResponse {
    private String summary;
    private List<AiTaskPlanItem> items = new ArrayList<>();

    public AiTaskPlanResponse() { }
    public AiTaskPlanResponse(String summary, List<AiTaskPlanItem> items) {
        this.summary = summary;
        this.items = items;
    }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public List<AiTaskPlanItem> getItems() { return items; }
    public void setItems(List<AiTaskPlanItem> items) { this.items = items; }
}
