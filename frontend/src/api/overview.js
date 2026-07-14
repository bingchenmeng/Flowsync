/*
 * 文件功能：封装首页总览统计接口。
 * 文件联系：Home.vue 调用本文件；后端 OverviewController 从四张业务表统计数量；
 * request.js 负责代理和统一 ApiResponse 解包。
 */
import request from './request'

/** GET /api/overview：返回成员、项目、任务、总结总数。 */
export function getOverview() { return request.get('/overview') }
