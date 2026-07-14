<!--
  文件功能：项目管理页，展示后端项目列表并提供前端搜索。
  文件联系：调用 src/api/project.js 的 getProjectList；该函数请求后端 ProjectController，
  后端通过 ProjectService 返回 Project 实体列表，本页使用 computed 完成项目名称筛选。
  本页通过 POST、PUT、DELETE 接口完成项目的新增、编辑和删除，数据最终写入 project_info。
-->
<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
    createProject,
    deleteProject,
    getProjectList,
    updateProject
} from '@/api/project'
import { getMemberList } from '@/api/member'
import { getCurrentUser } from '@/api/auth'

const currentUser = getCurrentUser()
const isLeader = ['负责人', '管理员'].includes(currentUser?.role)

// 搜索框内容：只在前端过滤已经从后端加载的数据。
const keyword = ref('')
const projects = ref([])
const members = ref([])
const loading = ref(false)
const memberLoading = ref(false)

// 根据关键字得到页面真正展示的项目列表。
const filteredProjects = computed(() => {
    const value = keyword.value.trim()
    return projects.value.filter(project => !value || project.name.includes(value))
})

/** 从 Spring Boot 后端加载项目列表。 */
async function loadProjects() {
    loading.value = true
    try {
        const response = await getProjectList()
        projects.value = response.data
    } catch (error) {
        console.error('项目列表请求失败：', error)
        ElMessage.error(error.response?.data?.message || '项目数据加载失败，请确认后端已启动')
    } finally {
        loading.value = false
    }
}

/**
 * 加载负责人候选人。
 * 项目表只保存 owner_id，本页使用 sys_user 的安全展示数据生成下拉选项，
 * 让用户选择真实姓名而不是手动填写数据库 ID。
 */
async function loadMembers() {
    memberLoading.value = true
    try {
        const response = await getMemberList()
        members.value = response.data
    } catch (error) {
        console.error('负责人列表请求失败：', error)
        ElMessage.error(error.response?.data?.message || '负责人列表加载失败')
    } finally {
        memberLoading.value = false
    }
}

const dialogVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)

// 弹窗表单只承载 project_info 可维护字段，progress 不允许前端直接修改。
const form = ref({
    name: '',
    description: '',
    status: '未开始',
    priority: '中',
    ownerId: null,
    startDate: '',
    endDate: ''
})

function resetForm() {
    editingId.value = null
    form.value = {
        name: '', description: '', status: '未开始', priority: '中',
        ownerId: null, startDate: '', endDate: ''
    }
}

/**
 * 打开新建项目弹窗。
 *
 * 权限规则（对应需求说明书 5.3、8.2）：
 * - 负责人/管理员可以创建项目；
 * - 普通成员只能查看项目，不能创建项目。
 *
 * 页面按钮已经使用 v-if="isLeader" 隐藏，但这里仍然再次校验，
 * 防止其他代码、浏览器缓存或误操作直接调用该方法绕过页面按钮限制。
 */
function openCreateDialog() {
    if (!isLeader) {
        ElMessage.warning('普通成员不能创建项目')
        return
    }

    resetForm()
    dialogVisible.value = true
}

/**
 * 打开项目编辑弹窗。
 * 普通成员没有编辑权限，即使页面操作列因异常显示，也不能继续打开编辑表单。
 */
function openEditDialog(project) {
    if (!isLeader) {
        ElMessage.warning('普通成员不能编辑项目')
        return
    }

    editingId.value = project.id
    form.value = {
        name: project.name || '',
        description: project.description || '',
        status: project.status || '未开始',
        priority: project.priority || '中',
        ownerId: project.ownerId || null,
        startDate: project.startDate || '',
        endDate: project.endDate || ''
    }
    dialogVisible.value = true
}

/**
 * 保存项目表单。
 *
 * 权限规则：普通成员不能新增或编辑项目。
 * 虽然成员看不到操作按钮，但这里仍在提交入口做一次校验，
 * 形成“界面隐藏 + 方法拦截”的双重前端保护。
 * 后端目前按需求说明书采用简化方案，不做角色权限校验，
 * 因此页面端不能遗漏这一步。
 */
async function saveProject() {
    if (!isLeader) {
        ElMessage.warning('普通成员不能新增或编辑项目')
        return
    }

    if (!form.value.name.trim()) {
        ElMessage.warning('请输入项目名称')
        return
    }
    saving.value = true
    try {
        if (editingId.value) {
            await updateProject(editingId.value, form.value)
            ElMessage.success('项目修改成功')
        } else {
            await createProject(form.value)
            ElMessage.success('项目创建成功')
        }
        dialogVisible.value = false
        await loadProjects()
    } catch (error) {
        console.error('项目保存失败：', error)
        ElMessage.error(error.response?.data?.message || '项目保存失败')
    } finally {
        saving.value = false
    }
}

/**
 * 删除项目。
 *
 * 权限规则：只有负责人/管理员可以删除项目。
 * 数据库层的外键仍会阻止删除存在任务或总结关联的项目；
 * 前端负责确认和提示，后端/数据库负责最终的数据完整性保护。
 */
async function removeProject(project) {
    if (!isLeader) {
        ElMessage.warning('普通成员不能删除项目')
        return
    }

    try {
        await ElMessageBox.confirm(
            `确定删除项目“${project.name}”吗？存在任务的项目无法删除。`,
            '删除确认',
            { type: 'warning' }
        )
        await deleteProject(project.id)
        await loadProjects()
        ElMessage.success('项目删除成功')
    } catch (error) {
        if (error !== 'cancel' && error !== 'close') {
            console.error('项目删除失败：', error)
            ElMessage.error('项目删除失败，可能存在关联任务或总结')
        }
    }
}

// 页面首次进入时同时加载项目列表和负责人候选人，保证打开新增/编辑弹窗即可选择成员。
onMounted(() => {
    loadProjects()
    loadMembers()
})
</script>

<template>
    <div class="page-shell" v-loading="loading">
        <div class="page-heading">
            <div><h1>项目管理</h1><p>创建、查看和维护团队项目</p></div>
            <!--
                需求说明书权限规则：
                - 负责人/管理员可以创建项目；
                - 普通成员只能查看项目，不能看到创建入口。

                这里必须使用 v-if，而不是只在保存时判断，
                这样成员进入页面时不会看到“新建项目”按钮。
                由于当前项目采用说明书规定的前端权限控制策略，
                currentUser.role 由登录接口返回并保存到 sessionStorage。
            -->
            <el-button
                v-if="isLeader"
                type="primary"
                @click="openCreateDialog"
            >
                + 新建项目
            </el-button>
        </div>
        <el-card class="content-card" shadow="never">
            <div class="toolbar">
                <el-input v-model="keyword" placeholder="搜索项目名称" clearable style="max-width: 280px" />
                <span>共 {{ filteredProjects.length }} 个项目</span>
            </div>
            <el-table :data="filteredProjects" border>
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="name" label="项目名称" min-width="220" />
                <el-table-column prop="owner" label="负责人" width="140" />
                <el-table-column prop="status" label="状态" width="120" />
                <el-table-column prop="priority" label="优先级" width="100" />
            <el-table-column label="进度" width="180">
                <template #default="scope">
                    <el-progress :percentage="scope.row.progress || 0" color="#79a66b" />
                </template>
            </el-table-column>
            <el-table-column v-if="isLeader" label="操作" width="170" fixed="right">
                <template #default="scope">
                    <el-button link type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
                    <el-button link type="danger" @click="removeProject(scope.row)">删除</el-button>
                </template>
            </el-table-column>
        </el-table>
        </el-card>

        <!-- 项目表单同时服务新增和编辑，提交后由后端完成业务校验和数据库写入。 -->
        <el-dialog
            v-model="dialogVisible"
            :title="editingId ? '编辑项目' : '新建项目'"
            width="560px"
        >
            <el-form label-width="90px">
                <el-form-item label="项目名称" required>
                    <el-input v-model="form.name" maxlength="100" show-word-limit />
                </el-form-item>
                <el-form-item label="项目说明">
                    <el-input v-model="form.description" type="textarea" maxlength="500" show-word-limit />
                </el-form-item>
                <el-form-item label="项目状态">
                    <el-select v-model="form.status" style="width: 100%">
                        <el-option label="未开始" value="未开始" />
                        <el-option label="进行中" value="进行中" />
                        <el-option label="已完成" value="已完成" />
                    </el-select>
                </el-form-item>
                <el-form-item label="优先级">
                    <el-select v-model="form.priority" style="width: 100%">
                        <el-option label="低" value="低" />
                        <el-option label="中" value="中" />
                        <el-option label="高" value="高" />
                    </el-select>
                </el-form-item>
                <!-- owner_id 最终写入 project_info；用户在页面上选择姓名，避免直接输入数据库编号。 -->
                <el-form-item label="负责人">
                    <el-select
                        v-model="form.ownerId"
                        placeholder="请选择负责人"
                        clearable
                        filterable
                        :loading="memberLoading"
                        style="width: 100%"
                    >
                        <el-option
                            v-for="member in members"
                            :key="member.id"
                            :label="`${member.realName}（${member.role || '成员'}）`"
                            :value="member.id"
                        />
                    </el-select>
                </el-form-item>
                <el-form-item label="开始日期">
                    <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
                </el-form-item>
                <el-form-item label="结束日期">
                    <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="dialogVisible = false">取消</el-button>
                <el-button type="primary" :loading="saving" @click="saveProject">保存</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<style scoped>
/* 项目管理页样式：与首页保持统一的米白和牛油果绿主题。 */
.page-shell { max-width: 1180px; margin: 0 auto; }
.page-heading { min-height: 96px; display: flex; align-items: center; justify-content: space-between; }
h1 { margin: 0; color: #355c3b; font-size: 28px; }
p { margin: 5px 0 0; color: #7d927d; }
.content-card { border: 1px solid #e8efdf; border-radius: 15px; background: #fffdf7; }
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 18px; color: #789078; }
:deep(.el-card__body) { padding: 24px; }
:deep(.el-table th.el-table__cell) { background: #f0f6e9; color: #668066; }
:deep(.el-table td.el-table__cell), :deep(.el-table th.el-table__cell) { border-color: #e1eadb; }
</style>
