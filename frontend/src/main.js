/*
 * 文件功能：Vue 应用启动入口，注册 Element Plus、Vue Router 和全局样式。
 * 文件联系：创建 App.vue 根组件；router/index.js 提供路由；
 * assets/main.css 提供全局主题；各页面通过 App.vue 的 RouterView 显示。
 */
import { createApp } from 'vue'
import App from './App.vue'

// 1. 引入 Element Plus 的核心组件库和样式文件
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './assets/main.css'

const app = createApp(App)

// 2. 让整个 Vue 实例加载 Element Plus 插件
app.use(ElementPlus)
app.use(router)

app.mount('#app')