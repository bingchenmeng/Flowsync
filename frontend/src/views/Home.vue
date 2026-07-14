<!--
  文件功能：系统总览，展示用户、项目、任务、总结四项真实统计及最近项目/任务。
  文件联系：overview.js -> /api/overview；project.js/task.js 查询最近数据；
  后端 OverviewController 从 sys_user、project_info、task_info、task_summary 统计。
-->
<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getOverview } from '@/api/overview'
import { getProjectList } from '@/api/project'
import { getTaskList } from '@/api/task'

const projects = ref([])
const tasks = ref([])
const counts = ref({ members: 0, projects: 0, tasks: 0, summaries: 0 })
const loading = ref(false)
const summary = computed(() => counts.value)

async function loadDashboard() {
    loading.value = true
    try {
        const [overview, projectResponse, taskResponse] = await Promise.all([getOverview(), getProjectList(), getTaskList()])
        counts.value = overview.data
        projects.value = projectResponse.data.slice(0, 6)
        tasks.value = taskResponse.data.slice(0, 6)
    } catch (error) {
        ElMessage.error(error.response?.data?.message || '首页数据加载失败')
    } finally {
        loading.value = false
    }
}

onMounted(loadDashboard)
</script>

<template>
    <div class="dashboard" v-loading="loading">
        <div class="page-heading"><div><h1>总览</h1><p>查看系统整体情况与最近动态</p></div><el-button plain @click="loadDashboard">刷新数据</el-button></div>
        <div class="summary-grid"><div class="summary-card"><span>成员总数</span><strong>{{ summary.members }}</strong></div><div class="summary-card"><span>项目总数</span><strong>{{ summary.projects }}</strong></div><div class="summary-card"><span>任务总数</span><strong>{{ summary.tasks }}</strong></div><div class="summary-card"><span>总结总数</span><strong>{{ summary.summaries }}</strong></div></div>
        <div class="content-grid"><section class="panel"><div class="panel-title">最近项目</div><el-table :data="projects" border><el-table-column prop="name" label="项目名称" min-width="220"/><el-table-column prop="status" label="状态" width="100"/><el-table-column prop="priority" label="优先级" width="100"/></el-table></section><section class="panel"><div class="panel-title">最近任务</div><el-table :data="tasks" border><el-table-column prop="title" label="任务标题" min-width="240"/><el-table-column prop="status" label="状态" width="100"/><el-table-column prop="priority" label="优先级" width="100"/></el-table></section></div>
    </div>
</template>

<style scoped>
.dashboard{max-width:1180px;margin:0 auto}.page-heading{min-height:96px;display:flex;justify-content:space-between;align-items:center}h1{margin:0;color:#355c3b;font-size:28px}.page-heading p{margin:4px 0 0;color:#7d927d}.summary-grid{display:grid;grid-template-columns:repeat(4,1fr);gap:18px;margin-bottom:18px}.summary-card{min-height:123px;padding:22px 25px;background:#fffdf7;border:1px solid #e8efdf;border-radius:15px}.summary-card span{color:#789078}.summary-card strong{display:block;margin-top:9px;color:#416b46;font-size:36px}.content-grid{display:grid;grid-template-columns:1fr 1fr;gap:18px}.panel{overflow:hidden;background:#fffdf7;border:1px solid #e8efdf;border-radius:15px}.panel-title{padding:17px 25px;border-bottom:1px solid #e8efdf;color:#426347;font-weight:600}.panel :deep(.el-table){width:calc(100% - 48px);margin:20px 24px 24px}:deep(.el-table th.el-table__cell){background:#f0f6e9;color:#668066}@media(max-width:900px){.summary-grid{grid-template-columns:repeat(2,1fr)}.content-grid{grid-template-columns:1fr}}
</style>
