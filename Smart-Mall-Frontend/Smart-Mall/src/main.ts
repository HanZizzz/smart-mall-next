import { createApp } from 'vue'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import 'element-plus/dist/index.css'
import './styles/global.scss'

import App from './App.vue'
import router from './router'

const app = createApp(App)

// 创建自定义 Pinia 实例，禁用调试日志
const pinia = createPinia()

// 配置 Pinia 选项
pinia.use(piniaPluginPersistedstate)

app.use(pinia)
app.use(router)

app.mount('#app')