/*
 * 文件功能：封装登录请求及当前用户会话保存。
 * 文件联系：Login.vue 调用 login；后端 AuthController 查询 sys_user；
 * 登录结果写入 sessionStorage，request.js 随后为业务接口自动附加 currentUserId。
 */
import request from './request'

export async function login(credentials) {
    const response = await request.post('/auth/login', credentials)
    const result = response.data
    sessionStorage.setItem('currentUser', JSON.stringify(result.user))
    sessionStorage.setItem('token', result.token)
    return result
}

export function logout() {
    sessionStorage.removeItem('currentUser')
    sessionStorage.removeItem('token')
}

export function getCurrentUser() {
    try {
        return JSON.parse(sessionStorage.getItem('currentUser') || 'null')
    } catch {
        return null
    }
}
