<!--
  文件功能：总结中心，展示 task_summary，并支持所有用户创建阶段总结/最终总结。
  文件联系：summary.js -> /api/summaries -> SummaryController -> SummaryService -> task_summary；
  项目和任务下拉数据来自 project.js/task.js，创建人由 request.js 自动传 currentUserId。
-->
<script setup>
import { onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getProjectList } from '@/api/project'
import { getTaskList } from '@/api/task'
import { createSummary as saveSummary, getSummaryList } from '@/api/summary'

const summaries = ref([])
const projects = ref([])
const tasks = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const submitting = ref(false)
const form = ref({ projectId: null, taskId: null, summaryType: '阶段总结', content: '' })

async function loadData() {
    loading.value = true
    try {
        const [summaryResponse, projectResponse, taskResponse] = await Promise.all([getSummaryList(), getProjectList(), getTaskList()])
        summaries.value = summaryResponse.data
        projects.value = projectResponse.data
        tasks.value = taskResponse.data
    } catch (error) {
        ElMessage.error(error.response?.data?.message || '总结数据加载失败')
    } finally {
        loading.value = false
    }
}

const projectTasks = () => tasks.value.filter(task => task.projectId === form.value.projectId)
function openCreateDialog() { form.value = { projectId: null, taskId: null, summaryType: '阶段总结', content: '' }; dialogVisible.value = true }
watch(() => form.value.projectId, () => { form.value.taskId = null })

async function submitSummary() {
    if (!form.value.projectId || !form.value.content.trim()) { ElMessage.warning('请选择项目并填写总结内容'); return }
    submitting.value = true
    try {
        await saveSummary({ ...form.value, content: form.value.content.trim() })
        dialogVisible.value = false
        await loadData()
        ElMessage.success('总结已保存到数据库')
    } catch (error) { ElMessage.error(error.response?.data?.message || '总结保存失败') }
    finally { submitting.value = false }
}

function showContent(summary) { ElMessage.info(summary.content) }
onMounted(loadData)
</script>

<template>
    <div class="page-shell" v-loading="loading">
        <div class="page-heading"><div><h1>总结中心</h1><p>记录项目阶段成果、问题和最终复盘</p></div><el-button type="primary" @click="openCreateDialog">+ 新建总结</el-button></div>
        <el-card class="content-card" shadow="never"><el-table :data="summaries" border><el-table-column prop="summaryType" label="类型" width="130"/><el-table-column prop="projectName" label="所属项目" min-width="220"/><el-table-column label="关联任务" min-width="220"><template #default="scope">{{ scope.row.taskTitle || '项目整体' }}</template></el-table-column><el-table-column prop="creatorName" label="作者" width="140"/><el-table-column prop="createTime" label="创建时间" width="190"/><el-table-column label="操作" width="100"><template #default="scope"><el-button link type="primary" @click="showContent(scope.row)">查看</el-button></template></el-table-column></el-table></el-card>
        <el-dialog v-model="dialogVisible" title="新建总结" width="540px"><el-form label-width="90px"><el-form-item label="项目"><el-select v-model="form.projectId" filterable style="width:100%"><el-option v-for="project in projects" :key="project.id" :label="project.name" :value="project.id"/></el-select></el-form-item><el-form-item label="任务"><el-select v-model="form.taskId" clearable filterable placeholder="可不关联具体任务" style="width:100%"><el-option v-for="task in projectTasks()" :key="task.id" :label="task.title" :value="task.id"/></el-select></el-form-item><el-form-item label="总结类型"><el-select v-model="form.summaryType" style="width:100%"><el-option label="阶段总结" value="阶段总结"/><el-option label="最终总结" value="最终总结"/></el-select></el-form-item><el-form-item label="总结内容"><el-input v-model="form.content" type="textarea" :rows="6" maxlength="2000" show-word-limit/></el-form-item></el-form><template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" :loading="submitting" @click="submitSummary">保存</el-button></template></el-dialog>
    </div>
</template>

<style scoped>
.page-shell{max-width:1180px;margin:0 auto}.page-heading{min-height:96px;display:flex;align-items:center;justify-content:space-between}h1{margin:0;color:#355c3b;font-size:28px}p{margin:5px 0 0;color:#7d927d}.content-card{border:1px solid #e8efdf;border-radius:15px;background:#fffdf7}:deep(.el-card__body){padding:24px}:deep(.el-table th.el-table__cell){background:#f0f6e9;color:#668066}
</style>
