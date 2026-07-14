/*
 * 文件功能：封装任务进度记录接口。
 * 文件联系：Progress.vue 使用本模块；request.js 自动添加 currentUserId；
 * 后端 TaskLogController 将记录写入 task_log，项目列表据此计算项目进度。
 */
import request from './request'

/** GET /api/task-logs，可选 taskId 筛选。 */
export function getTaskLogs(taskId) {
    return request.get('/task-logs', { params: taskId ? { taskId } : {} })
}

/** POST /api/task-logs：新增进度百分比和说明。 */
export function createTaskLog(log) {
    return request.post('/task-logs', log)
}
