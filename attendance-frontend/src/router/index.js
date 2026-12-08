import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import MainLayout from '../layout/MainLayout.vue'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/Login.vue'),
  },
  {
    path: '/',
    component: MainLayout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '首页' } },
      { path: 'employee-info', name: 'employeeInfo', component: () => import('../views/EmployeeInfo.vue'), meta: { title: '我的信息' } },
      { path: 'attendance-check', name: 'attendanceCheck', component: () => import('../views/Attendance.vue'), meta: { title: '考勤打卡', perm: 'attendance:check' } },
      { path: 'my-attendance', name: 'myAttendance', component: () => import('../views/MyAttendance.vue'), meta: { title: '我的考勤' } },
      { path: 'leave-apply', name: 'leaveApply', component: () => import('../views/Leave.vue'), meta: { title: '请假/补卡申请' } },
      { path: 'leave-approve', name: 'leaveApprove', component: () => import('../views/LeaveApprove.vue'), meta: { title: '审批管理', perm: 'leave:approve' } },
      { path: 'employee-manage', name: 'employeeManage', component: () => import('../views/EmployeeManage.vue'), meta: { title: '员工管理', perm: 'employee:manage' } },
      { path: 'attendance-rule', name: 'attendanceRule', component: () => import('../views/AttendanceRule.vue'), meta: { title: '考勤规则', perm: 'attendance:rule:manage' } },
      { path: 'attendance-report', name: 'attendanceReport', component: () => import('../views/AttendanceReport.vue'), meta: { title: '考勤报表', perm: 'attendance:view:all' } },
      { path: 'attendance-monthly-report', name: 'attendanceMonthlyReport', component: () => import('../views/AttendanceMonthlyReport.vue'), meta: { title: '考勤月报', perm: 'attendance:view:dept' } },
      { path: 'system-manage', name: 'systemManage', component: () => import('../views/SystemManage.vue'), meta: { title: '系统管理', perm: 'user:manage' } },
      { path: 'data-dict', name: 'dataDict', component: () => import('../views/DataDict.vue'), meta: { title: '数据字典', perm: 'dict:view' } },
      { path: 'company-info', name: 'companyInfo', component: () => import('../views/CompanyInfo.vue'), meta: { title: '公司信息', perm: 'company:manage' } },
      { path: 'salary', name: 'salary', component: () => import('../views/Salary.vue'), meta: { title: '薪资条', perm: 'salary:view:own' } },
      { path: 'operation-log', name: 'operationLog', component: () => import('../views/OperationLog.vue'), meta: { title: '操作日志', perm: 'system:log' } },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  const auth = useAuthStore()
  if (to.path === '/login') {
    if (auth.isLoggedIn) next('/dashboard')
    else next()
    return
  }
  if (!auth.isLoggedIn) {
    next('/login')
    return
  }
  if (to.meta.perm && !auth.hasPerm(to.meta.perm)) {
    next('/dashboard')
    return
  }
  next()
})

export default router
