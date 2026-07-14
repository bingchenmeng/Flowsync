<!--
  文件功能：进度跟踪页，展示 task_log 进度时间线并允许所有用户新增记录。
  文件联系：progress.js -> /api/task-logs -> TaskLogController -> TaskLogService -> task_log；
  项目进度由 ProjectMapper 根据每个任务最新日志动态计算，页面同时展示项目汇总和记录明细。
-->
<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getProjectList } from '@/api/project'
import { getTaskList } from '@/api/task'
import { createTaskLog, getTaskLogs } from '@/api/progress'

const projects = ref([])
const tasks = ref([])
const logs = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const form = ref({ taskId: null, progressPercent: 0, content: '' })

async function loadData() {
    loading.value = true
    try {
        const [projectResponse, taskResponse, logResponse] = await Promise.all([getProjectList(), getTaskList(), getTaskLogs()])
        projects.value = projectResponse.data
        tasks.value = taskResponse.data
        logs.value = logResponse.data
    } catch (error) {
        ElMessage.error(error.response?.data?.message || '进度数据加载失败')
    } finally {
        loading.value = false
    }
}

function openCreate() {
    form.value = { taskId: null, progressPercent: 0, content: '' }
    dialogVisible.value = true
}

async function saveLog() {
    if (!form.value.taskId || !form.value.content.trim()) {
        ElMessage.warning('请选择任务并填写进度说明')
        return
    }
    saving.value = true
    try {
        await createTaskLog({ ...form.value, content: form.value.content.trim() })
        dialogVisible.value = false
        await loadData()
        ElMessage.success('进度记录已保存')
    } catch (error) {
        ElMessage.error(error.response?.data?.message || '进度记录保存失败')
    } finally {
        saving.value = false
    }
}

onMounted(loadData)
</script>

<template>
    <div class="page-shell" v-loading="loading">
        <div class="page-heading"><div><h1>进度跟踪</h1><p>掌握项目进度并记录任务执行过程</p></div><el-button type="primary" @click="openCreate">+ 新增进度</el-button></div>
        <el-card class="content-card" shadow="never">
            <h3>项目整体进度</h3>
            <el-table :data="projects" border><el-table-column prop="name" label="项目名称" min-width="260" /><el-table-column prop="status" label="状态" width="130" /><el-table-column label="完成进度" min-width="360"><template #default="scope"><el-progress :percentage="scope.row.progress || 0" color="#79a66b" /></template></el-table-column></el-table>
        </el-card>
        <el-card class="content-card log-card" shadow="never">
            <h3>进度记录</h3>
            <el-table :data="logs" border><el-table-column prop="taskTitle" label="任务" min-width="240" /><el-table-column prop="progressPercent" label="进度" width="100"><template #default="scope">{{ scope.row.progressPercent }}%</template></el-table-column><el-table-column prop="content" label="说明" min-width="360" /><el-table-column prop="operatorName" label="记录人" width="130" /><el-table-column prop="createTime" label="记录时间" width="190" /></el-table>
        </el-card>
        <el-dialog v-model="dialogVisible" title="新增进度记录" width="540px"><el-form label-width="90px"><el-form-item label="任务"><el-select v-model="form.taskId" filterable style="width:100%"><el-option v-for="task in tasks" :key="task.id" :label="`${task.projectName} - ${task.title}`" :value="task.id" /></el-select></el-form-item><el-form-item label="进度"><el-slider v-model="form.progressPercent" :max="100" show-input /></el-form-item><el-form-item label="说明"><el-input v-model="form.content" type="textarea" maxlength="1000" show-word-limit /></el-form-item></el-form><template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" :loading="saving" @click="saveLog">保存</el-button></template></el-dialog>
    </div>
</template>

<style scoped>
.page-shell{max-width:1180px;margin:0 auto}.page-heading{min-height:96px;display:flex;align-items:center;justify-content:space-between}h1{margin:0;color:#355c3b;font-size:28px}p{margin:5px 0 0;color:#7d927d}.content-card{margin-bottom:18px;border:1px solid #e8efdf;border-radius:15px;background:#fffdf7}.content-card h3{margin:0 0 18px;color:#355c3b}:deep(.el-card__body){padding:24px}:deep(.el-table th.el-table__cell){background:#f0f6e9;color:#668066}
</style>
