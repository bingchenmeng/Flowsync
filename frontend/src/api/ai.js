/**
 * 文件功能：集中封装 FlowSync AI 功能接口。
 *
 * 业务联系：
 * - TaskBreakdown.vue 调用本文件获取 AI 任务建议；
 * - request.js 自动补充 currentUserId 并处理 /api 代理与 ApiResponse；
 * - 后端 AiController -> AiService -> DashScope 千问；
 * - 单任务建议只返回文本，不会自动修改 task_info。
 */
import request from './request'

/**
 * 获取单个任务的 AI 拆分建议。
 *
 * @param {Object} payload 项目名称、任务标题和任务说明
 * @returns {Promise} response.data 为 { suggestion }
 */
export function getTaskSuggestion(payload) {
    return request.post('/ai/task-suggestion', payload)
}

/**
 * 根据项目目标生成结构化任务拆解草稿。
 *
 * 业务链路：TaskBreakdown.vue -> /api/ai/task-plan -> AiService -> 千问；
 * 返回结果只保存在前端草稿区，负责人确认前不会写入 task_info。
 */
export function generateTaskPlan(payload) {
    return request.post('/ai/task-plan', payload)
}

/**
 * 导入负责人勾选并确认的 AI 任务草稿。
 *
 * 业务链路：前端确认 -> /api/ai/task-plan/import -> TaskService -> task_info。
 */
export function importTaskPlan(payload) {
    return request.post('/ai/task-plan/import', payload)
}
