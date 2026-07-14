package com.flowsync.backend.service;

import com.flowsync.backend.entity.Summary;
import com.flowsync.backend.mapper.SummaryMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 文件功能：组织项目总结和任务总结的业务流程。
 *
 * 业务联系：
 * - SummaryController 接收总结中心的 HTTP 请求；
 * - 本 Service 校验项目、总结类型和正文；
 * - SummaryMapper 负责读写 task_summary；
 * - Summary.vue 通过 API 展示和创建总结。
 */
@Service
public class SummaryService {

    private final SummaryMapper summaryMapper;

    public SummaryService(SummaryMapper summaryMapper) {
        this.summaryMapper = summaryMapper;
    }

    /** 查询总结列表。 */
    public List<Summary> getSummaryList() {
        return summaryMapper.findAll();
    }

    /** 新增总结；taskId 为空表示项目级总结。 */
    public Summary createSummary(Summary summary) {
        if (summary == null || summary.getProjectId() == null) {
            throw new IllegalArgumentException("所属项目不能为空");
        }
        if (!StringUtils.hasText(summary.getSummaryType())) {
            summary.setSummaryType("阶段总结");
        }
        if (!List.of("阶段总结", "最终总结").contains(summary.getSummaryType())) {
            throw new IllegalArgumentException("总结类型不合法");
        }
        if (summary.getContent() != null && summary.getContent().length() > 2000) {
            throw new IllegalArgumentException("总结内容不能超过2000个字符");
        }
        if (!StringUtils.hasText(summary.getContent())) {
            throw new IllegalArgumentException("总结内容不能为空");
        }
        summaryMapper.insert(summary);
        return summary;
    }
}
