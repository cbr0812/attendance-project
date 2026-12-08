<template>
  <el-card>
    <div class="toolbar">
      <el-button type="danger" @click="handleClear">清空日志</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="操作人" width="110" />
      <el-table-column prop="module" label="模块" width="110" />
      <el-table-column prop="operation" label="操作" width="140" />
      <el-table-column prop="method" label="方法" show-overflow-tooltip />
      <el-table-column prop="ip" label="IP" width="120" />
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'danger' : 'success'">{{ row.status === 0 ? '失败' : '成功' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="时间" width="170" />
    </el-table>
    <el-pagination
      v-model:current-page="page"
      :page-size="size"
      :total="total"
      layout="total, prev, pager, next"
      style="margin-top: 16px"
      @current-change="load"
    />
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listLogs, clearLogs } from '../api/log'

const list = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

async function load() {
  const data = await listLogs({ page: page.value, size: size.value })
  list.value = data.records
  total.value = data.total
}

async function handleClear() {
  try {
    await ElMessageBox.confirm('确认清空所有操作日志？', '提示', { type: 'warning' })
  } catch {
    return
  }
  await clearLogs()
  ElMessage.success('已清空')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  margin-bottom: 16px;
}
</style>
