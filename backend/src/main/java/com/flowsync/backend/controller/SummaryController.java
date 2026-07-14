package com.flowsync.backend.controller;

import com.flowsync.backend.common.ApiResponse;
import com.flowsync.backend.entity.Summary;
import com.flowsync.backend.service.SummaryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文件功能：提供 /api/summaries 总结查询和新增接口。
 * 文件联系：summary.js -> 本控制器 -> SummaryService -> SummaryMapper -> task_summary；
 * 查询关联项目、任务和作者，新增校验项目外键及总结正文。
 */
@RestController
@RequestMapping("/api/summaries")
public class SummaryController {
    private final SummaryService summaryService;
    public SummaryController(SummaryService summaryService) { this.summaryService = summaryService; }

    /** GET /api/summaries：查看项目和任务总结。 */
    @GetMapping
    public ApiResponse<List<Summary>> list() { return ApiResponse.success(summaryService.getSummaryList()); }

    /** POST /api/summaries：所有用户新增总结，创建人由 currentUserId 记录。 */
    @PostMapping
    public ResponseEntity<ApiResponse<Summary>> create(@RequestParam(required = false) Long currentUserId, @RequestBody Summary summary) {
        if (summary.getCreatedBy() == null) summary.setCreatedBy(currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("总结创建成功", summaryService.createSummary(summary)));
    }
}
