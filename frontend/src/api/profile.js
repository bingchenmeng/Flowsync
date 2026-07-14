/*
 * 文件功能：封装当前用户资料和修改密码接口。
 * 文件联系：Profile.vue 调用本文件；request.js 从 sessionStorage 获取 currentUserId；
 * 后端 UserController/UserService 持久化 sys_user，密码始终只在后端参与校验。
 */
import request from './request'

export function getProfile(id) { return request.get(`/users/${id}`) }
export function updateProfile(id, profile) { return request.put(`/users/${id}`, profile) }
export function updatePassword(data) { return request.post('/users/update-password', data) }
