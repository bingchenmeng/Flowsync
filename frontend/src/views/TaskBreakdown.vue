<!--
  文件功能：任务拆解页，严格实现需求说明书中的 AI 拆解闭环。

  业务流程：
  1. 负责人选择项目并输入任务目标；
  2. 前端调用 POST /api/ai/task-plan；
  3. 后端查询 sys_user，将成员名单交给千问并返回任务草稿；
  4. 页面允许负责人勾选任务、调整负责人和优先级；
  5. 点击导入后调用 POST /api/ai/task-plan/import；
  6. 后端通过 TaskService 写入 task_info；
  7. 页面重新查询当前项目任务。

  单任务建议：
  - 输入任务标题后点击“AI 建议”；
  - 调用 POST /api/ai/task-suggestion；
  - 建议只展示，不会自动写入数据库。
-->
<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getProjectList } from '@/api/project'
import { createTask, getTasksByProject } from '@/api/task'
import { getMemberList } from '@/api/member'
import { getTaskSuggestion, generateTaskPlan, importTaskPlan } from '@/api/ai'

const projects = ref([])
const members = ref([])
const selectedProjectId = ref(null)
const taskTitle = ref('')
const taskDescription = ref('')
const aiSuggestion = ref('')
const goal = ref('')
const planDescription = ref('')
const planSummary = ref('')
const planItems = ref([])
const selectedPlanItems = ref([])
const aiLoading = ref(false)
const planLoading = ref(false)
const importLoading = ref(false)
const tasks = ref([])
const loading = ref(false)
const submitting = ref(false)

const completedCount = computed(() => tasks.value.filter(task => task.status === '已完成').length)
const selectedCount = computed(() => selectedPlanItems.value.length)

async function loadProjects() {
    try {
        const response = await getProjectList()
        projects.value = response.data || []
        if (!selectedProjectId.value && projects.value.length) selectedProjectId.value = projects.value[0].id
    } catch (error) {
        console.error('项目列表请求失败：', error)
        ElMessage.error(error.response?.data?.message || '项目数据加载失败')
    }
}

async function loadMembers() {
    try {
        const response = await getMemberList()
        members.value = response.data || []
    } catch (error) {
        console.error('成员列表请求失败：', error)
        ElMessage.error(error.response?.data?.message || '成员数据加载失败')
    }
}

async function loadTasks() {
    if (!selectedProjectId.value) { tasks.value = []; return }
    loading.value = true
    try {
        const response = await getTasksByProject(selectedProjectId.value)
        tasks.value = response.data || []
    } catch (error) {
        console.error('项目任务请求失败：', error)
        ElMessage.error(error.response?.data?.message || '任务数据加载失败')
    } finally { loading.value = false }
}

/** 请求单任务建议：AI 结果只放在页面，不直接写入 task_info。 */
async function requestSuggestion() {
    if (!taskTitle.value.trim()) return ElMessage.warning('请先输入任务名称')
    const project = projects.value.find(item => item.id === selectedProjectId.value)
    aiLoading.value = true
    try {
        const response = await getTaskSuggestion({
            projectName: project?.name || '',
            title: taskTitle.value.trim(),
            description: taskDescription.value.trim()
        })
        aiSuggestion.value = response.data?.suggestion || ''
        ElMessage.success('AI 建议已生成')
    } catch (error) {
        console.error('AI 建议请求失败：', error)
        ElMessage.error(error.response?.data?.message || 'AI 建议生成失败')
    } finally { aiLoading.value = false }
}

/** 生成结构化任务拆解草稿，供负责人确认。 */
async function generatePlan() {
    const project = projects.value.find(item => item.id === selectedProjectId.value)
    if (!selectedProjectId.value) return ElMessage.warning('请先选择项目')
    if (!goal.value.trim()) return ElMessage.warning('请输入任务目标')
    planLoading.value = true
    try {
        const response = await generateTaskPlan({
            projectId: selectedProjectId.value,
            operatorId: getCurrentUserId(),
            projectName: project?.name || '',
            goal: goal.value.trim(),
            description: planDescription.value.trim()
        })
        planSummary.value = response.data?.summary || ''
        planItems.value = (response.data?.items || []).map(item => ({
            ...item,
            priority: item.priority || '中'
        }))
        selectedPlanItems.value = []
        ElMessage.success('AI 任务拆解完成，请确认后导入')
    } catch (error) {
        console.error('AI 任务拆解失败：', error)
        ElMessage.error(error.response?.data?.message || 'AI 任务拆解失败')
    } finally { planLoading.value = false }
}

/** 将勾选的草稿导入 task_info；导入前检查每条任务的负责人。 */
async function importPlan() {
    const items = selectedPlanItems.value
    if (!items.length) return ElMessage.warning('请至少勾选一条任务')
    if (items.some(item => !item.assigneeId)) return ElMessage.warning('请为每条选中的任务选择负责人')
    importLoading.value = true
    try {
        const response = await importTaskPlan({
            projectId: selectedProjectId.value,
            creatorId: getCurrentUserId(),
            items: items.map(({ checked, ...item }) => item)
        })
        ElMessage.success(`已导入 ${response.data?.importedCount || items.length} 条任务`)
        planItems.value = []
        selectedPlanItems.value = []
        planSummary.value = ''
        await loadTasks()
    } catch (error) {
        console.error('AI 任务导入失败：', error)
        ElMessage.error(error.response?.data?.message || 'AI 任务导入失败')
    } finally { importLoading.value = false }
}

function getCurrentUserId() {
    try { return JSON.parse(sessionStorage.getItem('currentUser') || '{}')?.id || null } catch { return null }
}

async function addTask() {
    if (!taskTitle.value.trim()) return ElMessage.warning('请输入任务名称')
    if (!selectedProjectId.value) return ElMessage.warning('请先选择项目')
    submitting.value = true
    try {
        await createTask({ projectId: selectedProjectId.value, title: taskTitle.value.trim(), description: taskDescription.value.trim(), aiSuggestion: aiSuggestion.value, status: '未开始', priority: '中' })
        taskTitle.value = ''; taskDescription.value = ''; aiSuggestion.value = ''
        await loadTasks(); ElMessage.success('任务已保存到数据库')
    } catch (error) { ElMessage.error(error.response?.data?.message || '任务新增失败') }
    finally { submitting.value = false }
}

function syncSelection(selection) { selectedPlanItems.value = selection }

onMounted(async () => { await Promise.all([loadProjects(), loadMembers()]); await loadTasks() })
watch(selectedProjectId, loadTasks)
</script>

<template>
    <div class="page-shell">
        <div class="page-heading"><div><h1>任务拆解</h1><p>AI 只提供建议，负责人确认后再导入任务</p></div></div>
        <el-card class="content-card" shadow="never">
            <div class="toolbar">
                <el-select v-model="selectedProjectId" placeholder="选择项目" style="width:260px"><el-option v-for="project in projects" :key="project.id" :label="project.name" :value="project.id" /></el-select>
                <span>已完成 {{ completedCount }} / {{ tasks.length }} 项</span>
            </div>

            <el-divider content-position="left">AI 任务拆解（核心功能）</el-divider>
            <div class="plan-form">
                <el-input v-model="goal" placeholder="输入任务目标，例如：完成课程项目后端开发" />
                <el-input v-model="planDescription" placeholder="补充说明（可选）" />
                <el-button type="primary" :loading="planLoading" @click="generatePlan">生成 AI 任务拆解</el-button>
            </div>
            <el-alert v-if="planSummary" :title="planSummary" type="success" show-icon class="plan-summary" />
            <el-table v-if="planItems.length" :data="planItems" border class="plan-table" @selection-change="syncSelection">
                <el-table-column type="selection" width="55" />
                <el-table-column prop="title" label="任务标题" min-width="220" />
                <el-table-column prop="description" label="任务说明" min-width="260" />
                <el-table-column label="负责人" width="180">
                    <template #default="scope"><el-select v-model="scope.row.assigneeId" placeholder="选择负责人"><el-option v-for="member in members" :key="member.id" :label="member.realName" :value="member.id" /></el-select></template>
                </el-table-column>
                <el-table-column label="优先级" width="120">
                    <template #default="scope"><el-select v-model="scope.row.priority"><el-option label="低" value="低" /><el-option label="中" value="中" /><el-option label="高" value="高" /></el-select></template>
                </el-table-column>
            </el-table>
            <div v-if="planItems.length" class="plan-actions"><span>已选择 {{ selectedCount }} 条</span><el-button type="success" :loading="importLoading" @click="importPlan">导入选中任务</el-button></div>

            <el-divider content-position="left">单任务 AI 建议</el-divider>
            <div class="add-row"><el-input v-model="taskTitle" placeholder="输入新任务名称" @keyup.enter="addTask" /><el-input v-model="taskDescription" placeholder="补充任务说明（可选）" /><el-button :loading="aiLoading" @click="requestSuggestion">AI 建议</el-button><el-button type="primary" :loading="submitting" @click="addTask">手动添加任务</el-button></div>
            <el-alert v-if="aiSuggestion" title="AI 任务建议" type="info" :description="aiSuggestion" show-icon closable @close="aiSuggestion = ''" />

            <el-divider content-position="left">当前项目任务</el-divider>
            <el-table v-loading="loading" :data="tasks" border>
                <el-table-column prop="id" label="#" width="70" /><el-table-column prop="title" label="任务名称" min-width="260" /><el-table-column prop="assigneeName" label="负责人" width="150" /><el-table-column prop="status" label="状态" width="130" /><el-table-column prop="priority" label="优先级" width="100" />
            </el-table>
        </el-card>
    </div>
</template>

<style scoped>
.page-shell{max-width:1180px;margin:0 auto}.page-heading{min-height:96px;display:flex;align-items:center}h1{margin:0;color:#355c3b;font-size:28px}p{margin:5px 0 0;color:#7d927d}.content-card{border:1px solid #e8efdf;border-radius:15px;background:#fffdf7}:deep(.el-card__body){padding:24px}.toolbar,.add-row,.plan-form,.plan-actions{display:flex;align-items:center;gap:14px;margin-bottom:18px;color:#789078}.add-row .el-input,.plan-form .el-input{max-width:420px}.plan-summary{margin-bottom:18px}.plan-table{margin-bottom:14px}:deep(.el-table th.el-table__cell){background:#f0f6e9;color:#668066}:deep(.el-table td.el-table__cell),:deep(.el-table th.el-table__cell){border-color:#e1eadb}
</style>
