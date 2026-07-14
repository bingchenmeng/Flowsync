/**
 * 文件功能：集中封装总结中心接口。
 *
 * 文件联系：
 * - Summary.vue 调用本文件加载和创建 task_summary；
 * - request.js 负责 /api 代理、当前用户参数和统一响应解包；
 * - 后端 TaskSummaryController 关联 project_info、task_info、sys_user 补充展示名称。
 */
import request from './request'

/** GET /api/summaries：查询全部总结。 */
export function getSummaryList() {
    return request.get('/summaries')
}

/** POST /api/summaries：创建项目或任务总结。 */
export function createSummary(summary) {
    return request.post('/summaries', summary)
}
