import './assets/main.css'

import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import router from './router'
import perm from './directives/perm'

import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

// 兼容旧版本会话：若缓存的 user 缺少 roles 数组（重构前旧格式），清除会话强制重新登录
try {
  const cached = JSON.parse(localStorage.getItem('user') || 'null')
  if (cached && !Array.isArray(cached.roles)) {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }
} catch {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
}

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(ElementPlus)
app.directive('perm', perm)

app.mount('#app')
