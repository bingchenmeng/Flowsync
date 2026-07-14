/**
 * 文件功能：集中封装项目模块接口。
 *
 * 文件联系：
 * - Home.vue、Project.vue、Progress.vue 使用本文件；
 * - request.js 统一请求 /api，并自动附加 currentUserId；
 * - 后端 ProjectController 对应 project_info，返回负责人和动态进度。
 */
import request from './request'

/** GET /api/projects：查询项目列表。 */
export function getProjectList() {
    return request.get('/projects')
}

/** POST /api/projects：创建项目。 */
export function createProject(project) {
    return request.post('/projects', project)
}

/** PUT /api/projects/{id}：修改项目。 */
export function updateProject(id, project) {
    return request.put(`/projects/${id}`, project)
}

/** DELETE /api/projects/{id}：删除项目。 */
export function deleteProject(id) {
    return request.delete(`/projects/${id}`)
}
