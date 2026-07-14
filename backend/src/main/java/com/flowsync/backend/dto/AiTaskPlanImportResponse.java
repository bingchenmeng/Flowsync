package com.flowsync.backend.dto;

/**
 * 文件功能：返回 AI 草稿导入结果。
 *
 * 业务联系：前端导入成功后刷新项目任务列表，确认数据已经写入 task_info。
 */
public class AiTaskPlanImportResponse {
    private int importedCount;

    public AiTaskPlanImportResponse() { }
    public AiTaskPlanImportResponse(int importedCount) { this.importedCount = importedCount; }
    public int getImportedCount() { return importedCount; }
    public void setImportedCount(int importedCount) { this.importedCount = importedCount; }
}
