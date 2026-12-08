<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-select v-model="employeeId" placeholder="选择员工" filterable style="width: 240px" @change="load">
          <el-option v-for="e in employees" :key="e.id" :label="`${e.name}（工号 ${e.id}）`" :value="e.id" />
        </el-select>
        <el-date-picker v-model="month" type="month" value-format="YYYY-MM" @change="load" />
      </div>
    </el-card>

    <el-card v-if="report" header="考勤汇总" style="margin-top: 16px">
      <div class="stat-row">
        <div v-for="c in cards" :key="c.label" class="stat-item">
          <div class="stat-icon" :style="{ background: c.gradient }">
            <el-icon><component :is="c.icon" /></el-icon>
          </div>
          <div>
            <div class="s-label">{{ c.label }}</div>
            <div class="s-value">{{ report.summary[c.key] ?? '-' }}</div>
          </div>
        </div>
      </div>
    </el-card>

    <el-card v-if="report" header="每日明细" style="margin-top: 16px">
      <el-table :data="report.records" border stripe>
        <el-table-column prop="workDate" label="日期" width="120" />
        <el-table-column prop="checkInTime" label="上班时间" />
        <el-table-column prop="checkOutTime" label="下班时间" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" effect="light">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getEmployeeList } from '../api/employee'
import { employeeReport } from '../api/attendance'
import { Calendar, AlarmClock, Timer, WarningFilled, Document } from '@element-plus/icons-vue'

const employees = ref([])
const employeeId = ref(null)
const month = ref(currentMonth())
const report = ref(null)

const cards = [
  { label: '出勤天数', key: 'attendanceDays', icon: Calendar, gradient: 'linear-gradient(135deg,#22b8c6,#1597a3)' },
  { label: '迟到', key: 'lateCount', icon: AlarmClock, gradient: 'linear-gradient(135deg,#f59e0b,#d97706)' },
  { label: '早退', key: 'earlyCount', icon: Timer, gradient: 'linear-gradient(135deg,#38bdf8,#0ea5e9)' },
  { label: '旷工', key: 'absentCount', icon: WarningFilled, gradient: 'linear-gradient(135deg,#f43f5e,#e11d48)' },
  { label: '缺卡', key: 'missingCount', icon: Document, gradient: 'linear-gradient(135deg,#909399,#6b7280)' },
]

function currentMonth() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
}

function statusType(s) {
  return { 出勤: 'success', 迟到: 'warning', 早退: 'warning', 旷工: 'danger', 缺卡: 'info' }[s] || 'info'
}

async function loadEmployees() {
  const data = await getEmployeeList({ page: 1, size: 100 })
  employees.value = data.records
}

async function load() {
  if (!employeeId.value) return
  report.value = await employeeReport({ employeeId: employeeId.value, month: month.value })
}

onMounted(loadEmployees)
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 12px;
}
.stat-row {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}
.stat-item {
  flex: 1;
  min-width: 150px;
  display: flex;
  align-items: center;
  gap: 12px;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 10px;
  padding: 14px;
}
.stat-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  color: #fff;
  font-size: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.s-label {
  color: #909399;
  font-size: 13px;
}
.s-value {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}
</style>
