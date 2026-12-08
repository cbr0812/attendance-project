<template>
  <el-card>
    <div class="toolbar">
      <el-radio-group v-model="type" @change="load">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button value="LEAVE">请假</el-radio-button>
        <el-radio-button value="MAKEUP">补卡</el-radio-button>
        <el-radio-button value="OVERTIME">加班</el-radio-button>
      </el-radio-group>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="applyType" label="类型" width="90">
        <template #default="{ row }">{{ typeText(row.applyType) }}</template>
      </el-table-column>
      <el-table-column prop="employeeId" label="员工ID" width="90" />
      <el-table-column prop="startTime" label="开始时间" />
      <el-table-column prop="endTime" label="结束时间" />
      <el-table-column prop="reason" label="事由" show-overflow-tooltip />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button type="success" size="small" @click="approve(row, true)">通过</el-button>
          <el-button type="danger" size="small" @click="approve(row, false)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pendingApplies, approveApply } from '../api/apply'

const list = ref([])
const type = ref('')

function typeText(t) {
  return { LEAVE: '请假', MAKEUP: '补卡', OVERTIME: '加班', COMP_TIME: '调休' }[t] || t
}

async function load() {
  list.value = await pendingApplies({ type: type.value || undefined })
}

async function approve(row, approved) {
  let comment = ''
  try {
    if (approved) {
      await ElMessageBox.confirm('确认通过该申请？', '提示', { type: 'warning' })
    } else {
      const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回', { inputType: 'textarea' })
      comment = value || ''
    }
  } catch {
    return
  }
  await approveApply(row.id, { approved, comment })
  ElMessage.success(approved ? '已通过' : '已驳回')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  margin-bottom: 16px;
}
</style>
