package com.flowsync.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flowsync.backend.dto.AiTaskPlanImportRequest;
import com.flowsync.backend.dto.AiTaskPlanImportResponse;
import com.flowsync.backend.dto.AiTaskPlanItem;
import com.flowsync.backend.dto.AiTaskPlanRequest;
import com.flowsync.backend.dto.AiTaskPlanResponse;
import com.flowsync.backend.dto.AiTaskSuggestionRequest;
import com.flowsync.backend.dto.AiTaskSuggestionResponse;
import com.flowsync.backend.entity.Member;
import com.flowsync.backend.entity.Task;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 文件功能：实现需求说明书中的 AI 单任务建议、AI 任务拆解和任务导入。
 *
 * 业务链路：
 * - AiController 接收前端请求；
 * - 本 Service 查询 sys_user，构造包含成员名单的提示词；
 * - 通过 DashScope OpenAI 兼容接口调用 qwen-plus；
 * - 解析结果后返回任务草稿；
 * - 只有负责人确认并调用导入接口时，才通过 TaskService 写入 task_info。
 *
 * 重要业务原则：
 * AI 只提供建议，不自动替用户创建任务；
 * 千问不可用或返回格式错误时，返回可人工调整的兜底方案；
 * 导入前再次校验项目、标题、优先级和负责人，避免无效外键进入数据库。
 */
@Service
public class AiService {

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final MemberService memberService;
    private final TaskService taskService;

    @Value("${dashscope.api-key:}")
    private String apiKey;
    @Value("${dashscope.model:qwen-plus}")
    private String model;
    @Value("${dashscope.base-url:https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions}")
    private String endpoint;

    public AiService(ObjectMapper objectMapper, MemberService memberService, TaskService taskService) {
        this.objectMapper = objectMapper;
        this.memberService = memberService;
        this.taskService = taskService;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    /**
     * 生成单任务建议：只返回文本，不改变 task_info。
     */
    public AiTaskSuggestionResponse suggest(AiTaskSuggestionRequest request) {
        validateSuggestionRequest(request);
        String fallback = buildFallbackSuggestion(request);
        if (!StringUtils.hasText(apiKey)) return new AiTaskSuggestionResponse(fallback);
        try {
            String content = callQwen(
                    "你是一个简单直接的项目任务助手。请用最容易理解的中文输出，给出：1.建议拆分的子任务；2.执行顺序；3.风险提醒。控制在300字以内。",
                    "项目名称：" + request.getProjectName() + "\n任务标题：" + request.getTitle()
                            + "\n任务说明：" + (request.getDescription() == null ? "无" : request.getDescription()),
                    false
            );
            return new AiTaskSuggestionResponse(StringUtils.hasText(content) ? content.trim() : fallback);
        } catch (Exception exception) {
            return new AiTaskSuggestionResponse(fallback);
        }
    }

    /**
     * 生成结构化任务拆解草稿。
     * 成员名单来自数据库，提示词要求模型只能使用名单中的 assigneeId。
     */
    public AiTaskPlanResponse createPlan(AiTaskPlanRequest request) {
        validatePlanRequest(request);
        List<Member> members = memberService.getMemberList();
        if (members.isEmpty()) throw new IllegalArgumentException("系统中暂无可分配任务的成员");

        AiTaskPlanResponse fallback = buildFallbackPlan();
        if (!StringUtils.hasText(apiKey)) return fallback;

        try {
            String prompt = buildPlanPrompt(request, members);
            String content = callQwen(
                    "你是一个项目任务拆解助手。请把大任务拆成可以直接执行的小任务。"
                            + "每个任务必须有 assigneeId，且必须是名单中的 id。只返回严格 JSON，不要解释，不要 markdown。",
                    prompt,
                    true
            );
            AiTaskPlanResponse result = parsePlan(content);
            normalizePlan(result, members);
            return result;
        } catch (Exception exception) {
            return fallback;
        }
    }

    /**
     * 导入负责人确认后的草稿。
     * 每一条草稿都通过现有 TaskService 写入 task_info，保证任务校验规则复用。
     */
    public AiTaskPlanImportResponse importPlan(AiTaskPlanImportRequest request) {
        if (request == null || request.getProjectId() == null) throw new IllegalArgumentException("项目编号不能为空");
        if (request.getCreatorId() == null) throw new IllegalArgumentException("导入人不能为空");
        if (request.getItems() == null || request.getItems().isEmpty()) throw new IllegalArgumentException("至少选择一条任务");

        Set<Long> memberIds = new HashSet<>();
        for (Member member : memberService.getMemberList()) memberIds.add(member.getId());
        int count = 0;
        for (AiTaskPlanItem item : request.getItems()) {
            if (item == null || !StringUtils.hasText(item.getTitle())) throw new IllegalArgumentException("AI 任务标题不能为空");
            if (item.getAssigneeId() == null || !memberIds.contains(item.getAssigneeId())) {
                throw new IllegalArgumentException("每个导入任务必须选择有效负责人");
            }
            Task task = new Task();
            task.setProjectId(request.getProjectId());
            task.setTitle(item.getTitle().trim());
            task.setDescription(item.getDescription());
            task.setAssigneeId(item.getAssigneeId());
            task.setCreatorId(request.getCreatorId());
            task.setStatus("未开始");
            task.setPriority(StringUtils.hasText(item.getPriority()) ? item.getPriority() : "中");
            task.setAiSuggestion("该任务由 AI 任务拆解生成，导入前已由负责人确认。");
            task.setDueDate(item.getSuggestedDays() == null ? null : LocalDate.now().plusDays(item.getSuggestedDays()));
            taskService.createTask(task);
            count++;
        }
        return new AiTaskPlanImportResponse(count);
    }

    private String callQwen(String systemPrompt, String userPrompt, boolean jsonMode) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("temperature", 0.3);
        if (jsonMode) body.put("response_format", Map.of("type", "json_object"));
        body.put("messages", new Object[]{
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt)
        });
        HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                .timeout(Duration.ofSeconds(45))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) throw new IllegalStateException("千问接口调用失败");
        return objectMapper.readTree(response.body()).path("choices").path(0).path("message").path("content").asText();
    }

    private String buildPlanPrompt(AiTaskPlanRequest request, List<Member> members) {
        StringBuilder people = new StringBuilder();
        for (Member member : members) people.append(member.getId()).append(" - ").append(member.getRealName()).append("\n");
        return "项目名称：" + request.getProjectName() + "\n任务目标：" + request.getGoal()
                + "\n补充说明：" + (request.getDescription() == null ? "无" : request.getDescription())
                + "\n可选成员名单（id - 姓名）：\n" + people;
    }

    private AiTaskPlanResponse parsePlan(String content) throws Exception {
        String json = content == null ? "" : content.trim();
        if (json.startsWith("```") ) json = json.replaceFirst("^```(?:json)?\\s*", "").replaceFirst("\\s*```$", "");
        JsonNode root = objectMapper.readTree(json);
        AiTaskPlanResponse result = new AiTaskPlanResponse();
        result.setSummary(root.path("summary").asText("AI 任务拆解结果"));
        List<AiTaskPlanItem> items = new ArrayList<>();
        for (JsonNode node : root.path("items")) items.add(objectMapper.treeToValue(node, AiTaskPlanItem.class));
        result.setItems(items);
        if (items.isEmpty()) throw new IllegalArgumentException("AI 没有生成任务");
        return result;
    }

    private void normalizePlan(AiTaskPlanResponse result, List<Member> members) {
        Set<Long> ids = new HashSet<>();
        for (Member member : members) ids.add(member.getId());
        Long fallbackId = members.get(0).getId();
        for (AiTaskPlanItem item : result.getItems()) {
            if (!StringUtils.hasText(item.getTitle())) throw new IllegalArgumentException("AI 返回了空任务");
            if (!List.of("低", "中", "高").contains(item.getPriority())) item.setPriority("中");
            if (item.getSuggestedDays() == null || item.getSuggestedDays() < 1) item.setSuggestedDays(1);
            if (item.getAssigneeId() == null || !ids.contains(item.getAssigneeId())) item.setAssigneeId(fallbackId);
        }
    }

    private AiTaskPlanResponse buildFallbackPlan() {
        List<AiTaskPlanItem> items = new ArrayList<>();
        items.add(planItem("准备资料", "明确需求、整理输入资料和验收标准"));
        items.add(planItem("执行主体", "按照目标完成主要开发或业务工作"));
        items.add(planItem("检查总结", "检查结果、修复问题并整理交付物"));
        return new AiTaskPlanResponse("未配置千问或调用失败，已生成可人工调整的兜底任务方案。", items);
    }

    private AiTaskPlanItem planItem(String title, String description) {
        AiTaskPlanItem item = new AiTaskPlanItem();
        item.setTitle(title); item.setDescription(description); item.setPriority("中"); item.setSuggestedDays(1); return item;
    }

    private void validateSuggestionRequest(AiTaskSuggestionRequest request) {
        if (request == null || !StringUtils.hasText(request.getProjectName())) throw new IllegalArgumentException("项目名称不能为空");
        if (!StringUtils.hasText(request.getTitle())) throw new IllegalArgumentException("任务标题不能为空");
    }

    private void validatePlanRequest(AiTaskPlanRequest request) {
        if (request == null || request.getProjectId() == null) throw new IllegalArgumentException("项目编号不能为空");
        if (!StringUtils.hasText(request.getProjectName())) throw new IllegalArgumentException("项目名称不能为空");
        if (!StringUtils.hasText(request.getGoal())) throw new IllegalArgumentException("任务目标不能为空");
    }

    private String buildFallbackSuggestion(AiTaskSuggestionRequest request) {
        return "建议拆分：1.明确任务目标和输入资料；2.完成任务主体工作；3.检查结果并整理交付物。\n"
                + "执行顺序：先准备资料，再执行主体，最后检查总结。\n"
                + "风险提醒：注意需求遗漏、进度延期和交付物不完整。";
    }
}
