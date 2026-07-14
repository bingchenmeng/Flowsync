<!--
  文件功能：个人信息页，读取并持久化当前用户资料，支持修改密码。
  文件联系：profile.js -> /api/users/{id} -> UserController -> UserService -> sys_user；
  当前用户来自 sessionStorage，request.js 会把 currentUserId 自动附加到业务请求。
-->
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getCurrentUser } from '@/api/auth'
import { getProfile, updatePassword, updateProfile } from '@/api/profile'

const currentUser = getCurrentUser()
const loading = ref(false)
const saving = ref(false)
const passwordSaving = ref(false)
const profile = reactive({ realName: '', email: '', phone: '', role: '' })
const password = reactive({ oldPassword: '', newPassword: '' })

async function loadProfile() {
    if (!currentUser?.id) return
    loading.value = true
    try {
        const response = await getProfile(currentUser.id)
        Object.assign(profile, response.data)
    } catch (error) {
        ElMessage.error(error.response?.data?.message || '个人资料加载失败')
    } finally {
        loading.value = false
    }
}

async function saveProfile() {
    saving.value = true
    try {
        const response = await updateProfile(currentUser.id, profile)
        Object.assign(profile, response.data)
        sessionStorage.setItem('currentUser', JSON.stringify({ ...currentUser, ...response.data }))
        ElMessage.success('个人资料已保存')
    } catch (error) {
        ElMessage.error(error.response?.data?.message || '个人资料保存失败')
    } finally {
        saving.value = false
    }
}

async function savePassword() {
    if (!password.oldPassword || !password.newPassword) {
        ElMessage.warning('请输入旧密码和新密码')
        return
    }
    passwordSaving.value = true
    try {
        await updatePassword(password)
        password.oldPassword = ''
        password.newPassword = ''
        ElMessage.success('密码修改成功')
    } catch (error) {
        ElMessage.error(error.response?.data?.message || '密码修改失败')
    } finally {
        passwordSaving.value = false
    }
}

onMounted(loadProfile)
</script>

<template>
    <div class="page-shell" v-loading="loading">
        <div class="page-heading"><div><h1>个人信息</h1><p>查看资料并修改登录密码</p></div></div>
        <div class="profile-grid">
            <el-card class="content-card" shadow="never">
                <el-form :model="profile" label-width="90px">
                    <el-form-item label="用户名"><el-input :model-value="currentUser?.username" disabled /></el-form-item>
                    <el-form-item label="真实姓名"><el-input v-model="profile.realName" /></el-form-item>
                    <el-form-item label="角色"><el-input v-model="profile.role" disabled /></el-form-item>
                    <el-form-item label="邮箱"><el-input v-model="profile.email" /></el-form-item>
                    <el-form-item label="电话"><el-input v-model="profile.phone" /></el-form-item>
                    <el-button type="primary" :loading="saving" @click="saveProfile">保存资料</el-button>
                </el-form>
            </el-card>
            <el-card class="content-card" shadow="never">
                <h3>修改密码</h3>
                <el-form :model="password" label-width="90px">
                    <el-form-item label="旧密码"><el-input v-model="password.oldPassword" type="password" show-password /></el-form-item>
                    <el-form-item label="新密码"><el-input v-model="password.newPassword" type="password" show-password /></el-form-item>
                    <el-button type="primary" :loading="passwordSaving" @click="savePassword">修改密码</el-button>
                </el-form>
            </el-card>
        </div>
    </div>
</template>

<style scoped>
.page-shell{max-width:1180px;margin:0 auto}.page-heading{min-height:96px;display:flex;align-items:center}h1{margin:0;color:#355c3b;font-size:28px}p{margin:5px 0 0;color:#7d927d}.profile-grid{display:grid;grid-template-columns:1fr 1fr;gap:18px}.content-card{border:1px solid #e8efdf;border-radius:15px;background:#fffdf7}.content-card h3{margin-top:0;color:#355c3b}@media(max-width:760px){.profile-grid{grid-template-columns:1fr}}
</style>
