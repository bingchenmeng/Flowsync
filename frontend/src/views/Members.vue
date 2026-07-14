<!--
  文件功能：成员列表页，展示 flowsync.sys_user 中的团队成员信息。
  文件联系：调用 src/api/member.js；后端链路为 MemberController -> MemberService
  -> MemberMapper -> sys_user。页面只展示后端返回的安全字段，不接收 password。
-->
<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getMemberList } from '@/api/member'

/** 后端返回的成员列表，页面表格直接使用该响应式数据。 */
const members = ref([])
const loading = ref(false)

/** 页面加载时查询真实成员数据。 */
async function loadMembers() {
    loading.value = true
    try {
        const response = await getMemberList()
        members.value = response.data.map(member => ({
            ...member,
            name: member.realName,
            status: '正常'
        }))
    } catch (error) {
        console.error('成员列表请求失败：', error)
        ElMessage.error('成员数据加载失败，请确认后端已启动')
    } finally {
        loading.value = false
    }
}

function inviteMember() {
    ElMessage.info('邀请成员接口尚未实现')
}

onMounted(loadMembers)
</script>

<template>
    <div class="page-shell">
        <div class="page-heading">
            <div><h1>成员列表</h1><p>查看项目团队成员及其协作状态</p></div>
            <el-button type="primary" @click="inviteMember">+ 邀请成员</el-button>
        </div>
        <el-card class="content-card" shadow="never">
            <el-table v-loading="loading" :data="members" border>
                <el-table-column prop="name" label="成员" min-width="200" />
                <el-table-column prop="username" label="用户名" min-width="160" />
                <el-table-column prop="role" label="角色" width="150" />
                <el-table-column prop="email" label="邮箱" min-width="260" />
                <el-table-column prop="phone" label="电话" width="160" />
                <el-table-column prop="status" label="状态" width="130" />
            </el-table>
        </el-card>
    </div>
</template>

<style scoped>
.page-shell { max-width: 1180px; margin: 0 auto; }
.page-heading { min-height: 96px; display: flex; align-items: center; justify-content: space-between; }
h1 { margin: 0; color: #355c3b; font-size: 28px; }
p { margin: 5px 0 0; color: #7d927d; }
.content-card { border: 1px solid #e8efdf; border-radius: 15px; background: #fffdf7; }
:deep(.el-card__body) { padding: 24px; }
:deep(.el-table th.el-table__cell) { background: #f0f6e9; color: #668066; }
:deep(.el-table td.el-table__cell), :deep(.el-table th.el-table__cell) { border-color: #e1eadb; }
</style>