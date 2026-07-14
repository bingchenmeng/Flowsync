package com.flowsync.backend.controller;

import com.flowsync.backend.common.ApiResponse;
import com.flowsync.backend.dto.AiTaskPlanImportRequest;
import com.flowsync.backend.dto.AiTaskPlanImportResponse;
import com.flowsync.backend.dto.AiTaskPlanRequest;
import com.flowsync.backend.dto.AiTaskPlanResponse;
import com.flowsync.backend.dto.AiTaskSuggestionRequest;
import com.flowsync.backend.dto.AiTaskSuggestionResponse;
import com.flowsync.backend.service.AiService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 文件功能：提供需求说明书规定的 AI 业务接口入口。
 *
 * 接口联系：
 * - POST /api/ai/task-suggestion：单任务文字建议；
 * - POST /api/ai/task-plan：结构化任务拆解；
 * - POST /api/ai/task-plan/import：负责人确认后批量写入 task_info。
 *
 * Controller 只负责 HTTP 参数和统一响应，提示词、千问调用、结果校验和数据库导入由 AiService 完成。
 */
@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    /** 针对单个任务生成拆分、执行顺序和风险提醒。 */
    @PostMapping("/task-suggestion")
    public ApiResponse<AiTaskSuggestionResponse> taskSuggestion(@RequestBody AiTaskSuggestionRequest request) {
        return ApiResponse.success("AI 建议生成成功", aiService.suggest(request));
    }

    /** 根据项目目标生成可供负责人确认的任务草稿。 */
    @PostMapping("/task-plan")
    public ApiResponse<AiTaskPlanResponse> taskPlan(@RequestBody AiTaskPlanRequest request) {
        return ApiResponse.success("AI 任务拆解完成", aiService.createPlan(request));
    }

    /** 将负责人勾选并确认的任务草稿批量导入 task_info。 */
    @PostMapping("/task-plan/import")
    public ApiResponse<AiTaskPlanImportResponse> importTaskPlan(@RequestBody AiTaskPlanImportRequest request) {
        return ApiResponse.success("AI 任务导入成功", aiService.importPlan(request));
    }
}
