<!--
  文件功能：FlowSync 登录后的主布局，提供菜单、角色可见性和退出登录。
  文件联系：router/index.js 决定页面访问权限；RouterView 渲染各业务页面；
  auth.js 清理 sessionStorage；currentUser.role 按需求书控制负责人专属任务拆解和管理按钮。
-->
<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCurrentUser, logout } from '@/api/auth'

const route = useRoute()
const router = useRouter()
const storedUser = ref(getCurrentUser())
const currentUser = computed(() => storedUser.value)
watch(() => route.name, () => { storedUser.value = getCurrentUser() })
const isLeader = computed(() => ['负责人', '管理员'].includes(currentUser.value?.role))

function handleLogout() {
    logout()
    ElMessage.success('已退出登录')
    router.push('/login')
}
</script>

<template>
  <RouterView v-if="route.name === 'login'" />
  <el-container v-else class="app-layout">
    <el-aside width="220px" class="sidebar">
      <div class="brand"><strong>FlowSync</strong><span>小组任务协同</span></div>
      <el-menu router :default-active="route.path" class="side-menu">
        <div class="menu-group-title">工作台</div>
        <el-menu-item index="/">⌂　总览</el-menu-item>
        <div class="menu-group-title">业务管理</div>
        <el-menu-item index="/project">▣　项目管理</el-menu-item>
        <el-menu-item v-if="isLeader" index="/task-breakdown">✧　任务拆解</el-menu-item>
        <el-menu-item index="/task">▣　任务管理</el-menu-item>
        <el-menu-item index="/progress">ⓘ　进度跟踪</el-menu-item>
        <el-menu-item index="/summary">▤　总结中心</el-menu-item>
        <div class="menu-group-title">系统信息</div>
        <el-menu-item index="/members">♙　成员列表</el-menu-item>
        <el-menu-item index="/profile">♟　个人信息</el-menu-item>
      </el-menu>
      <div class="user-footer"><span>{{ currentUser?.realName || '未登录' }}</span><el-button link type="danger" @click="handleLogout">退出</el-button></div>
    </el-aside>
    <el-container><el-main class="main-content"><RouterView /></el-main></el-container>
  </el-container>
</template>

<style scoped>
.app-layout{min-height:100vh;background:#f7f5ec}.sidebar{position:relative;min-height:100vh;overflow:hidden;background:#fffdf7;border-right:1px solid #dfe9d7}.brand{height:93px;padding:18px 24px;border-bottom:1px solid #e6eddf}.brand strong{display:block;color:#365c3a;font-size:24px}.brand span{display:block;margin-top:2px;color:#789078;font-size:13px}.side-menu{border:none;background:#fffdf7;padding-top:10px}.menu-group-title{padding:11px 24px 5px;color:#9aaa91;font-size:13px}:deep(.el-menu-item){height:46px;line-height:46px;padding-left:25px!important;color:#4c6650;font-size:14px}:deep(.el-menu-item:hover){background:#edf4e7;color:#477b4d}:deep(.el-menu-item.is-active){background:#dfeeda;border-right:3px solid #79a66b;color:#3f7548;font-weight:600}.main-content{min-width:0;padding:0 26px 40px;background:#f7f5ec}.user-footer{position:absolute;right:0;bottom:0;width:100%;height:52px;padding:0 18px;box-sizing:border-box;border-top:1px solid #e6eddf;display:flex;align-items:center;justify-content:space-between;color:#4c6650;font-size:13px}
</style>
