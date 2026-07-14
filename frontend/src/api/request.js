/*
 * 文件功能：统一创建前端 Axios 客户端，负责 FlowSync 所有接口的通信规则。
 *
 * 文件联系：
 * - project.js、task.js、member.js、summary.js 都复用本文件；
 * - vite.config.js 将 /api 请求代理到 Spring Boot 8080；
 * - 后端 ApiResponse 统一返回 success、message、data，本客户端成功时自动取出 data；
 * - 后端失败时保留完整响应，页面可以从 error.response.data.message 显示业务提示。
 *
 * 业务规则：
 * 1. 前端只请求 /api，不在页面和模块中写死 localhost:8080；
 * 2. currentUserId 从 sessionStorage 读取并自动附加到业务请求；
 * 3. 登录接口不自动附加 currentUserId；
 * 4. 当前采用需求说明书规定的简化认证方案，不实现 JWT/Session。
 */
import axios from 'axios'

const request = axios.create({
    baseURL: '/api',
    timeout: 10000
})

request.interceptors.request.use(config => {
    const rawUser = sessionStorage.getItem('currentUser')

    if (rawUser && !config.url?.includes('/auth/login')) {
        try {
            const currentUser = JSON.parse(rawUser)
            if (currentUser?.id != null) {
                config.params = {
                    ...(config.params || {}),
                    currentUserId: currentUser.id
                }
            }
        } catch (error) {
            console.warn('当前用户信息解析失败，将按无用户参数发送请求')
        }
    }

    return config
})

request.interceptors.response.use(
    response => {
        // 统一响应成功时，把页面真正需要的 data 提升为 response.data。
        // 这样页面不需要在每个接口中重复写 response.data.data。
        if (response.data && typeof response.data === 'object' && 'success' in response.data) {
            if (!response.data.success) {
                return Promise.reject({ response })
            }
            response.data = response.data.data
        }
        return response
    },
    error => Promise.reject(error)
)

export default request
