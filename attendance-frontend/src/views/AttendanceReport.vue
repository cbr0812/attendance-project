<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-date-picker
          v-model="month"
          type="month"
          placeholder="选择月份"
          value-format="YYYY-MM"
          @change="load"
        />
        <el-button type="primary" @click="handleExport">导出 CSV</el-button>
      </div>
    </el-card>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card header="部门出勤率">
          <div ref="rateChartRef" style="height: 340px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card header="考勤状态分布（天）">
          <div ref="stackChartRef" style="height: 340px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card header="考勤明细" style="margin-top: 16px">
      <el-table :data="list" border stripe>
        <el-table-column prop="deptName" label="部门" />
        <el-table-column prop="totalDays" label="排班天数" />
        <el-table-column prop="presentDays" label="出勤天数" />
        <el-table-column prop="lateDays" label="迟到天数" />
        <el-table-column prop="absentDays" label="旷工天数" />
        <el-table-column label="出勤率" width="140">
          <template #default="{ row }">
            <span :style="{ color: row.attendanceRate < 90 ? '#f56c6c' : '#67c23a' }">
              {{ row.attendanceRate }}%
            </span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { deptRate, exportReport } from '../api/report'

const month = ref(currentMonth())
const list = ref([])
const rateChartRef = ref()
const stackChartRef = ref()
let rateChart = null
let stackChart = null

function currentMonth() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
}

async function load() {
  list.value = await deptRate({ month: month.value })
  renderCharts()
}

function renderCharts() {
  if (!rateChart) rateChart = echarts.init(rateChartRef.value)
  if (!stackChart) stackChart = echarts.init(stackChartRef.value)

  const depts = list.value.map((d) => d.deptName)
  const rotate = depts.length > 6 ? 30 : 0

  // 图一：部门出勤率
  rateChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 30, top: 30, bottom: 40 },
    xAxis: { type: 'category', data: depts, axisLabel: { rotate, color: '#606266' } },
    yAxis: { type: 'value', max: 100, axisLabel: { formatter: '{value}%' }, splitLine: { lineStyle: { color: '#f0f2f5' } } },
    series: [
      {
        name: '出勤率',
        type: 'bar',
        barMaxWidth: 40,
        data: list.value.map((d) => d.attendanceRate),
        label: { show: true, position: 'top', formatter: '{c}%', color: '#1597a3' },
        itemStyle: {
          borderRadius: [6, 6, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#4fd1db' },
            { offset: 1, color: '#22b8c6' },
          ]),
        },
      },
    ],
  })

  // 图二：考勤状态堆叠
  stackChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['出勤', '迟到', '旷工'], top: 0 },
    grid: { left: 50, right: 30, top: 40, bottom: 40 },
    xAxis: { type: 'category', data: depts, axisLabel: { rotate, color: '#606266' } },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0f2f5' } } },
    series: [
      { name: '出勤', type: 'bar', stack: 'total', barMaxWidth: 40, data: list.value.map((d) => d.presentDays), itemStyle: { color: '#22b8c6' } },
      { name: '迟到', type: 'bar', stack: 'total', data: list.value.map((d) => d.lateDays), itemStyle: { color: '#f59e0b' } },
      { name: '旷工', type: 'bar', stack: 'total', data: list.value.map((d) => d.absentDays), itemStyle: { color: '#f43f5e' } },
    ],
  })
}

function handleResize() {
  rateChart?.resize()
  stackChart?.resize()
}

async function handleExport() {
  await exportReport(month.value)
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
  load()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (rateChart) {
    rateChart.dispose()
    rateChart = null
  }
  if (stackChart) {
    stackChart.dispose()
    stackChart = null
  }
})
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 12px;
}
</style>
