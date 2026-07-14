package com.flowsync.backend.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * 文件功能：承载负责人确认后的 AI 任务导入请求。
 *
 * 业务联系：
 * - 前端只提交用户勾选并确认的草稿；
 * - AiController 调用 AiService 批量转换为 Task；
 * - 最终通过 TaskService 写入 task_info；
 * - creatorId 记录实际导入人。
 */
public class AiTaskPlanImportRequest {
    private Long projectId;
    private Long creatorId;
    private List<AiTaskPlanItem> items = new ArrayList<>();

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public Long getCreatorId() { return creatorId; }
    public void setCreatorId(Long creatorId) { this.creatorId = creatorId; }
    public List<AiTaskPlanItem> getItems() { return items; }
    public void setItems(List<AiTaskPlanItem> items) { this.items = items; }
}
