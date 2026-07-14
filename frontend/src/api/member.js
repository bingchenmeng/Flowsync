/**
 * 文件功能：集中封装用户/成员查询接口。
 *
 * 文件联系：
 * - Members.vue 使用本文件展示 sys_user；
 * - Project.vue 和任务表单复用成员数据选择负责人；
 * - request.js 统一处理 /api 代理、currentUserId 和 ApiResponse；
 * - 后端 UserController 查询 sys_user，返回结果不包含 password。
 */
import request from './request'

/** GET /api/users：查询全部安全用户信息。 */
export function getMemberList() {
    return request.get('/users')
}
