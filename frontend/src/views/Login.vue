<!--
  文件功能：登录页面，按需求书使用用户名和密码登录并保存简化 token。
  文件联系：调用 auth.js -> /api/auth/login -> AuthController -> UserService -> sys_user；
  成功后写入 sessionStorage，路由进入系统总览。
-->
<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api/auth'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

async function submit() {
    if (!form.username.trim() || !form.password) {
        ElMessage.warning('请输入用户名和密码')
        return
    }
    loading.value = true
    try {
        await login(form)
        ElMessage.success('登录成功')
        await router.push('/')
    } catch (error) {
        ElMessage.error(error.response?.data?.message || '登录失败')
    } finally {
        loading.value = false
    }
}
</script>

<template>
    <div class="login-page">
        <el-card class="login-card" shadow="never">
            <h1>FlowSync</h1>
            <p>小组任务协同管理系统</p>
            <el-form @submit.prevent="submit">
                <el-form-item><el-input v-model="form.username" placeholder="用户名" /></el-form-item>
                <el-form-item><el-input v-model="form.password" type="password" show-password placeholder="密码" @keyup.enter="submit" /></el-form-item>
                <el-button type="primary" :loading="loading" class="submit-button" @click="submit">登录</el-button>
            </el-form>
        </el-card>
    </div>
</template>

<style scoped>
.login-page{min-height:100vh;display:grid;place-items:center;background:#f7f5ec}.login-card{width:380px;padding:28px;border:1px solid #e1eadb;background:#fffdf7}.login-card h1{margin:0;color:#355c3b;text-align:center;font-size:32px}.login-card p{margin:8px 0 28px;color:#789078;text-align:center}.submit-button{width:100%}
</style>
