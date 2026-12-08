<template>
  <router-view />
</template>

<script setup>
import { onMounted } from 'vue'
import { useAuthStore } from './stores/auth'

const auth = useAuthStore()

// 页面加载时刷新当前用户权限，避免权限变更后仍使用本地缓存的旧权限
onMounted(async () => {
  if (auth.isLoggedIn) {
    try {
      await auth.refresh()
    } catch {
      // token 失效或网络异常时忽略，后续请求会按 401 处理
    }
  }
})
</script>
