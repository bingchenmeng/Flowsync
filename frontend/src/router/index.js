/*
 * 文件功能：集中管理 FlowSync 页面路由和登录访问控制。
 * 文件联系：main.js 注册路由；App.vue 根据路由渲染业务页面；Login.vue 完成认证；
 * 路由守卫读取 sessionStorage 的 currentUser，未登录用户只能访问登录页。
 * 负责人专属菜单由 App.vue 根据 currentUser.role 控制显示，符合需求书前端权限策略。
 */
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
    { path: '/login', name: 'login', component: () => import('@/views/Login.vue'), meta: { public: true } },
    { path: '/', name: 'home', component: () => import('@/views/Home.vue') },
    { path: '/project', name: 'project', component: () => import('@/views/Project.vue') },
    { path: '/task-breakdown', name: 'task-breakdown', component: () => import('@/views/TaskBreakdown.vue'), meta: { leaderOnly: true } },
    { path: '/task', name: 'task', component: () => import('@/views/Task.vue') },
    { path: '/progress', name: 'progress', component: () => import('@/views/Progress.vue') },
    { path: '/summary', name: 'summary', component: () => import('@/views/Summary.vue') },
    { path: '/members', name: 'members', component: () => import('@/views/Members.vue') },
    { path: '/profile', name: 'profile', component: () => import('@/views/Profile.vue') },
    { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes,
    scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
    const currentUser = sessionStorage.getItem('currentUser')
    if (!to.meta.public && !currentUser) return { name: 'login' }
    if (to.name === 'login' && currentUser) return { name: 'home' }
    if (to.meta.leaderOnly) {
        try {
            const user = JSON.parse(currentUser || 'null')
            if (user?.role !== '负责人' && user?.role !== '管理员') return { name: 'home' }
        } catch {
            return { name: 'login' }
        }
    }
    return true
})

export default router
