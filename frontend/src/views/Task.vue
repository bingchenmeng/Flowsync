<!--
  文件功能：任务管理页，负责任务查询、筛选、新增、完整编辑、状态更新和删除。
  文件联系：
  - task.js 统一调用 /api/tasks；
  - project.js 和 member.js 为任务表单提供项目、负责人下拉数据；
  - 后端链路为 TaskController -> TaskService -> TaskMapper -> MySQL task_info；
  - 项目负责人可以维护任务全部字段，成员只能编辑自己负责任务的状态；
  - computed 只负责页面筛选，保存和状态操作成功后才刷新数据库数据。
-->
<script setup>
/**
 * 任务管理页业务逻辑。
 * 页面进入时读取 task_info，搜索和状态筛选在前端完成；状态修改通过 API 写回数据库。
 */
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
    createTask,
    deleteTask,
    getTaskList,
    updateTask,
    updateTaskStatus
} from '@/api/task'
import { getMemberList } from '@/api/member'
import { getProjectList } from '@/api/project'
import { getCurrentUser } from '@/api/auth'

const currentUser = getCurrentUser()
const isLeader = ['负责人', '管理员'].includes(currentUser?.role)

function canUpdateStatus(task) {
    return isLeader || task.assigneeId === currentUser?.id
}

const keyword = ref('')
const statusFilter = ref('全部')
const tasks = ref([])
const projects = ref([])
const members = ref([])
const loading = ref(false)
const memberLoading = ref(false)

// 编辑弹窗同时服务负责人完整编辑和成员状态更新，具体禁用规则由 isLeader 决定。
const dialogVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)
const form = ref(createEmptyForm())

function createEmptyForm() {
    return {
        projectId: null,
        parentId: null,
        title: '',
        description: '',
        assigneeId: null,
        status: '未开始',
        priority: '中',
        dueDate: '',
        aiSuggestion: ''
    }
}

// 计算属性只负责页面展示筛选，不改变后端原始任务数组。
const filteredTasks = computed(() => {
    const value = keyword.value.trim()
    return tasks.value.filter(task =>
        (!value || task.title.includes(value)) &&
        (statusFilter.value === '全部' || task.status === statusFilter.value)
    )
})

async function loadTasks() {
    loading.value = true
    try {
        const response = await getTaskList()
        tasks.value = response.data
    } catch (error) {
        console.error('任务列表请求失败：', error)
        ElMessage.error(error.response?.data?.message || '任务数据加载失败，请确认后端已启动')
    } finally {
        loading.value = false
    }
}

// 项目和成员数据为任务表单提供可读的选择项，最终提交的仍然是数据库外键 ID。
async function loadFormOptions() {
    memberLoading.value = true
    try {
        const [projectResponse, memberResponse] = await Promise.all([
            getProjectList(),
            getMemberList()
        ])
        projects.value = projectResponse.data
        members.value = memberResponse.data
    } catch (error) {
        console.error('任务表单选项加载失败：', error)
        ElMessage.error(error.response?.data?.message || '任务表单选项加载失败')
    } finally {
        memberLoading.value = false
    }
}

function openCreateDialog() {
    editingId.value = null
    form.value = createEmptyForm()
    dialogVisible.value = true
}

// 编辑时把数据库记录完整回填；成员进入时也能看到任务，但只有状态字段可修改。
function openEditDialog(task) {
    editingId.value = task.id
    form.value = {
        projectId: task.projectId,
        parentId: task.parentId || null,
        title: task.title || '',
        description: task.description || '',
        assigneeId: task.assigneeId || null,
        status: task.status || '未开始',
        priority: task.priority || '中',
        dueDate: task.dueDate || '',
        aiSuggestion: task.aiSuggestion || ''
    }
    dialogVisible.value = true
}

async function saveTask() {
    if (!form.value.title.trim()) {
        ElMessage.warning('请输入任务标题')
        return
    }
    if (!form.value.projectId) {
        ElMessage.warning('请选择所属项目')
        return
    }

    saving.value = true
    try {
        if (editingId.value) {
            // 成员只提交状态接口，后端不会接收或修改其他字段。
            if (!isLeader) {
                await updateTaskStatus(editingId.value, form.value.status)
                ElMessage.success('任务状态更新成功')
            } else {
                await updateTask(editingId.value, form.value)
                ElMessage.success('任务修改成功')
            }
        } else {
            await createTask(form.value)
            ElMessage.success('任务创建成功')
        }
        dialogVisible.value = false
        await loadTasks()
    } catch (error) {
        console.error('任务保存失败：', error)
        ElMessage.error(error.response?.data?.message || '任务保存失败')
    } finally {
        saving.value = false
    }
}

// 状态按钮先调用后端，成功后再更新本地数据，避免页面显示与数据库不一致。
async function finishTask(task) {
    const nextStatus = task.status === '已完成' ? '未开始' : '已完成'
    try {
        await updateTaskStatus(task.id, nextStatus)
        task.status = nextStatus
        ElMessage.success('任务状态已更新')
    } catch (error) {
        console.error('任务状态更新失败：', error)
        ElMessage.error('任务状态更新失败')
    }
}

// 删除前先二次确认，避免误删；数据库外键会继续保护已有日志的任务。
async function removeTask(task) {
    try {
        await ElMessageBox.confirm(
            `确定删除任务“${task.title}”吗？已有进度记录的任务可能无法删除。`,
            '删除确认',
            { type: 'warning' }
        )
        await deleteTask(task.id)
        await loadTasks()
        ElMessage.success('任务已删除')
    } catch (error) {
        if (error !== 'cancel' && error !== 'close') {
            console.error('任务删除失败：', error)
            ElMessage.error('任务删除失败，可能存在关联的进度记录或总结')
        }
    }
}

onMounted(async () => {
    await loadTasks()
    await loadFormOptions()
})
</script>

<template>
    <div class="page-shell" v-loading="loading"><div class="page-heading"><div><h1>任务管理</h1><p>统一查看、筛选和更新团队任务</p></div><el-button v-if="isLeader" type="primary" @click="openCreateDialog">+ 新建任务</el-button></div>
        <el-card class="content-card" shadow="never"><div class="toolbar"><el-input v-model="keyword" clearable placeholder="搜索任务标题" style="max-width:280px" /><el-select v-model="statusFilter" style="width:140px"><el-option v-for="status in ['全部','未开始','进行中','已完成']" :key="status" :label="status" :value="status" /></el-select><span>共 {{ filteredTasks.length }} 条</span></div>
            <el-table :data="filteredTasks" border><el-table-column prop="title" label="任务标题" min-width="280" /><el-table-column prop="projectName" label="所属项目" min-width="200" /><el-table-column prop="assigneeName" label="负责人" width="130" /><el-table-column prop="status" label="状态" width="120" /><el-table-column prop="priority" label="优先级" width="100" /><el-table-column label="操作" width="260"><template #default="scope"><el-button v-if="canUpdateStatus(scope.row)" link type="primary" @click="finishTask(scope.row)">{{ scope.row.status === '已完成' ? '重置任务' : '标记完成' }}</el-button><el-button v-if="isLeader || canUpdateStatus(scope.row)" link type="primary" @click="openEditDialog(scope.row)">{{ isLeader ? '编辑' : '更新状态' }}</el-button><el-button v-if="isLeader" link type="danger" @click="removeTask(scope.row)">删除</el-button></template></el-table-column></el-table>
        </el-card>

        <!--
            任务编辑弹窗同时覆盖说明书中的两种场景：
            1. 负责人可以维护任务全部字段；
            2. 成员只能修改自己负责任务的状态，其余字段全部禁用。
            新增任务只对负责人开放，因此新增时表单字段均可填写。
        -->
        <el-dialog
            v-model="dialogVisible"
            :title="editingId ? (isLeader ? '编辑任务' : '更新任务状态') : '新建任务'"
            width="620px"
        >
            <el-form label-width="90px">
                <el-form-item label="所属项目" required>
                    <el-select v-model="form.projectId" :disabled="!isLeader || !!editingId" :loading="memberLoading" filterable style="width:100%" placeholder="请选择项目">
                        <el-option v-for="project in projects" :key="project.id" :label="project.name" :value="project.id" />
                    </el-select>
                </el-form-item>
                <el-form-item label="任务标题" required>
                    <el-input v-model="form.title" :disabled="!isLeader" maxlength="100" show-word-limit />
                </el-form-item>
                <el-form-item label="任务说明">
                    <el-input v-model="form.description" :disabled="!isLeader" type="textarea" maxlength="1000" show-word-limit />
                </el-form-item>
                <el-form-item label="负责人">
                    <el-select v-model="form.assigneeId" :disabled="!isLeader" :loading="memberLoading" filterable clearable style="width:100%" placeholder="请选择负责人">
                        <el-option v-for="member in members" :key="member.id" :label="`${member.realName}（${member.role || '成员'}）`" :value="member.id" />
                    </el-select>
                </el-form-item>
                <el-form-item label="任务状态" required>
                    <el-select v-model="form.status" style="width:100%">
                        <el-option label="未开始" value="未开始" />
                        <el-option label="进行中" value="进行中" />
                        <el-option label="已完成" value="已完成" />
                    </el-select>
                </el-form-item>
                <el-form-item label="优先级">
                    <el-select v-model="form.priority" :disabled="!isLeader" style="width:100%">
                        <el-option label="低" value="低" />
                        <el-option label="中" value="中" />
                        <el-option label="高" value="高" />
                    </el-select>
                </el-form-item>
                <el-form-item label="截止日期">
                    <el-date-picker v-model="form.dueDate" :disabled="!isLeader" type="date" value-format="YYYY-MM-DD" style="width:100%" />
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="dialogVisible = false">取消</el-button>
                <el-button type="primary" :loading="saving" @click="saveTask">保存</el-button>
            </template>
        </el-dialog>
    </div>
</template>
<style scoped>
.page-shell{max-width:1180px;margin:0 auto}.page-heading{min-height:96px;display:flex;align-items:center}h1{margin:0;color:#355c3b;font-size:28px}p{margin:5px 0 0;color:#7d927d}.content-card{border:1px solid #e8efdf;border-radius:15px;background:#fffdf7}:deep(.el-card__body){padding:24px}.toolbar{display:flex;align-items:center;gap:14px;margin-bottom:18px;color:#789078}.toolbar span{margin-left:auto}:deep(.el-table th.el-table__cell){background:#f0f6e9;color:#668066}:deep(.el-table td.el-table__cell),:deep(.el-table th.el-table__cell){border-color:#e1eadb}
</style>