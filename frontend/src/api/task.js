/**
 * 文件功能：集中封装任务模块接口。
 *
 * 文件联系：
 * - Task.vue 和 TaskBreakdown.vue 使用本文件；
 * - request.js 统一 /api 代理、currentUserId 和 ApiResponse 解包；
 * - 后端 TaskController 对应 task_info，并关联项目和用户名称。
 */
import request from './request'

/** GET /api/tasks，可选 projectId 筛选。 */
export function getTaskList(projectId) {
    return request.get('/tasks', { params: projectId ? { projectId } : {} })
}

/** 兼容任务拆解页的项目筛选调用。 */
export function getTasksByProject(projectId) {
    return getTaskList(projectId)
}

/** POST /api/tasks：创建任务。 */
export function createTask(task) {
    return request.post('/tasks', task)
}

/** PUT /api/tasks/{id}：负责人编辑任务全部字段。 */
export function updateTask(id, task) {
    return request.put(`/tasks/${id}`, task)
}

/** PUT /api/tasks/{id}/status：更新任务状态。 */
export function updateTaskStatus(id, status) {
    return request.put(`/tasks/${id}/status`, { status })
}

/** DELETE /api/tasks/{id}：删除任务。 */
export function deleteTask(id) {
    return request.delete(`/tasks/${id}`)
}
