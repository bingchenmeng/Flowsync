/*
 * 文件功能：Vite 开发服务器配置，负责 Vue 开发环境、路径别名和后端代理。
 *
 * 文件联系：
 * - main.js 启动 Vue 应用并使用这里的开发服务器；
 * - src/api/request.js 统一请求 /api；
 * - proxy 将 /api 转发到 Spring Boot 8080，符合需求说明书的前后端通信方案；
 * - 前端开发服务固定使用 8081，避免页面地址与后端地址混淆。
 */
import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

export default defineConfig({
  server: {
    port: 8081,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  plugins: [vue(), vueDevTools()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  }
})
