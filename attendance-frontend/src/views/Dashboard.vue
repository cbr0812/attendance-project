<template>
  <el-card class="welcome-card" shadow="never">
    <div class="welcome-inner">
      <div>
        <h2 class="welcome-title">你好，{{ auth.user?.username }} 👋</h2>
        <p class="welcome-sub">今天是 {{ today }}，祝工作顺利。</p>
      </div>
      <div class="welcome-role">
        <el-icon class="welcome-icon"><OfficeBuilding /></el-icon>
        <span>{{ roleName }}</span>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { useAuthStore } from '../stores/auth'
import { OfficeBuilding } from '@element-plus/icons-vue'

const auth = useAuthStore()

const roleName = computed(() => {
  const map = {
    ROLE_EMPLOYEE: '员工',
    ROLE_DEPT_MANAGER: '部门主管',
    ROLE_HR: '系统管理员',
  }
  return map[auth.roles[0]] || '未分配'
})

const today = new Date().toLocaleDateString('zh-CN')
</script>

<style scoped>
.welcome-card {
  border-radius: 12px;
}
.welcome-inner {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.welcome-title {
  margin: 0 0 8px;
  color: #2c3e50;
  font-size: 22px;
}
.welcome-sub {
  color: #909399;
  margin: 0;
  font-size: 14px;
}
.welcome-role {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #1597a3;
  font-weight: 600;
  font-size: 16px;
}
.welcome-icon {
  font-size: 22px;
}
</style>
