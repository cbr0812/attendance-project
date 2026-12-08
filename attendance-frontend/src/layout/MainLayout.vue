<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="aside">
      <div class="logo">
        <div class="logo-icon"><el-icon><OfficeBuilding /></el-icon></div>
        <span class="logo-text">考勤管理平台</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :default-openeds="['common', 'special']"
        router
        background-color="transparent"
        text-color="#5b6b70"
        active-text-color="#22b8c6"
        class="menu"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>

        <el-sub-menu index="common">
          <template #title>
            <el-icon><Grid /></el-icon>
            <span>个人管理</span>
          </template>
          <el-menu-item v-for="m in visibleCommonMenus" :key="m.path" :index="m.path">
            <el-icon><component :is="m.icon" /></el-icon>
            <span>{{ m.title }}</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu v-if="visibleSpecialMenus.length" index="special">
          <template #title>
            <el-icon><Star /></el-icon>
            <span>考勤管理</span>
          </template>
          <el-menu-item v-for="m in visibleSpecialMenus" :key="m.path" :index="m.path">
            <el-icon><component :is="m.icon" /></el-icon>
            <span>{{ m.title }}</span>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container class="right-container">
      <el-header class="header">
        <div class="header-title">{{ $route.meta.title || '' }}</div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" class="avatar">{{ avatarText }}</el-avatar>
              <span class="username">{{ auth.user?.username }}</span>
              <el-tag size="small" class="role-tag" effect="plain">{{ roleName }}</el-tag>
              <el-icon class="caret"><CaretBottom /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import {
  HomeFilled, Grid, Star, User, AlarmClock, Calendar, EditPen, Stamp, UserFilled,
  Setting, DataAnalysis, DataLine, Money, Notebook, OfficeBuilding, Document, Lock,
  SwitchButton, CaretBottom,
} from '@element-plus/icons-vue'

const auth = useAuthStore()
const router = useRouter()

// 个人管理：仅「我的信息」（所有账号可见）
const commonMenus = [
  { path: '/employee-info', title: '我的信息', icon: User },
]

// 考勤管理：其余功能（按权限显隐）
const specialMenus = [
  { path: '/attendance-check', title: '考勤打卡', icon: AlarmClock, perm: 'attendance:check' },
  { path: '/my-attendance', title: '我的考勤', icon: Calendar, perm: 'attendance:view:own' },
  { path: '/leave-apply', title: '请假/补卡申请', icon: EditPen, perm: 'leave:apply' },
  { path: '/salary', title: '薪资条', icon: Money, perm: 'salary:view:own' },
  { path: '/attendance-monthly-report', title: '考勤月报', icon: DataLine, perms: ['attendance:view:dept', 'attendance:view:all'] },
  { path: '/leave-approve', title: '审批管理', icon: Stamp, perm: 'leave:approve' },
  { path: '/employee-manage', title: '员工管理', icon: UserFilled, perm: 'employee:manage' },
  { path: '/attendance-rule', title: '考勤规则', icon: Setting, perm: 'attendance:rule:manage' },
  { path: '/attendance-report', title: '考勤报表', icon: DataAnalysis, perm: 'attendance:view:all' },
  { path: '/data-dict', title: '数据字典', icon: Notebook, perm: 'dict:view' },
  { path: '/company-info', title: '公司信息', icon: OfficeBuilding, perm: 'company:manage' },
  { path: '/operation-log', title: '操作日志', icon: Document, perm: 'system:log' },
  { path: '/system-manage', title: '系统管理', icon: Lock, perm: 'user:manage' },
]

function visible(m) {
  if (m.perms) return m.perms.some((p) => auth.hasPerm(p))
  if (m.perm) return auth.hasPerm(m.perm)
  return true
}
const visibleCommonMenus = computed(() => commonMenus.filter(visible))
const visibleSpecialMenus = computed(() => specialMenus.filter(visible))

const roleName = computed(() => {
  const map = {
    ROLE_EMPLOYEE: '员工',
    ROLE_DEPT_MANAGER: '部门主管',
    ROLE_HR: '系统管理员',
  }
  const r = auth.roles[0]
  return r ? map[r] || r : '未分配'
})

const avatarText = computed(() => (auth.user?.username || '?').slice(0, 1).toUpperCase())

function handleCommand(cmd) {
  if (cmd === 'logout') {
    auth.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}
.aside {
  background: #fff;
  border-right: 1px solid #eef1f2;
  display: flex;
  flex-direction: column;
}
.logo {
  height: 60px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 20px;
  border-bottom: 1px solid #f0f3f4;
}
.logo-icon {
  width: 34px;
  height: 34px;
  border-radius: 9px;
  background: linear-gradient(135deg, #22b8c6, #1597a3);
  color: #fff;
  font-size: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 10px rgba(34, 184, 198, 0.3);
}
.logo-text {
  font-size: 17px;
  font-weight: 700;
  color: #2c3e50;
  letter-spacing: 0.5px;
}
.menu {
  flex: 1;
  border-right: none;
  padding: 8px 10px;
  overflow-y: auto;
}
.menu :deep(.el-menu-item),
.menu :deep(.el-sub-menu__title) {
  height: 46px;
  line-height: 46px;
  margin: 3px 0;
  border-radius: 8px;
  position: relative;
}
.menu :deep(.el-menu-item:hover),
.menu :deep(.el-sub-menu__title:hover) {
  background: #f0f9fa;
}
.menu :deep(.el-menu-item.is-active) {
  background: #e6f7f9;
  color: #22b8c6;
  font-weight: 600;
}
.menu :deep(.el-menu-item.is-active::before) {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 22px;
  border-radius: 2px;
  background: #22b8c6;
}
.right-container {
  display: flex;
  flex-direction: column;
}
.header {
  height: 60px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  box-shadow: 0 1px 4px rgba(20, 90, 96, 0.06);
  z-index: 1;
}
.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  padding-left: 10px;
  border-left: 3px solid #22b8c6;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #303133;
  outline: none;
}
.avatar {
  background: linear-gradient(135deg, #22b8c6, #1597a3);
  color: #fff;
  font-weight: 600;
}
.username {
  font-weight: 500;
}
.role-tag {
  color: #1597a3;
  border-color: #8fdde3;
  background: #e6f7f9;
}
.caret {
  color: #909399;
}
.main {
  background: #f0f5f6;
  padding: 16px;
}
</style>
