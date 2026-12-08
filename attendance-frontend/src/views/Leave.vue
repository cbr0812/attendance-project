<template>
  <div>
    <el-card header="提交异常申请（请假 / 补卡 / 加班 / 调休）">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="类型" prop="applyType">
          <el-select v-model="form.applyType" placeholder="选择类型" style="width: 200px">
            <el-option label="请假" value="LEAVE" />
            <el-option label="补卡" value="MAKEUP" />
            <el-option label="加班" value="OVERTIME" />
            <el-option label="调休" value="COMP_TIME" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="开始时间" />
        </el-form-item>
        <el-form-item label="结束" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="结束时间" />
        </el-form-item>
        <el-form-item label="事由" prop="reason">
          <el-input v-model="form.reason" type="textarea" :rows="3" />
        </el-form-item>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提交申请</el-button>
      </el-form>
    </el-card>

    <el-card header="我的申请" style="margin-top: 16px">
      <el-table :data="list" border>
        <el-table-column prop="applyType" label="类型" width="90">
          <template #default="{ row }">{{ typeText(row.applyType) }}</template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" />
        <el-table-column prop="endTime" label="结束时间" />
        <el-table-column prop="reason" label="事由" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="approveComment" label="审批意见" show-overflow-tooltip />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { applyAttendance, myApplies } from '../api/apply'

const formRef = ref()
const form = reactive({ applyType: '', startTime: '', endTime: '', reason: '' })
const rules = {
  applyType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
}
const list = ref([])
const submitting = ref(false)

function typeText(t) {
  return { LEAVE: '请假', MAKEUP: '补卡', OVERTIME: '加班', COMP_TIME: '调休' }[t] || t
}
function statusText(s) {
  return { PENDING: '待审批', APPROVED: '通过', REJECTED: '驳回' }[s] || s
}
function statusType(s) {
  return { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }[s] || 'info'
}

async function load() {
  list.value = await myApplies()
}

async function handleSubmit() {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  submitting.value = true
  try {
    await applyAttendance({ ...form })
    ElMessage.success('申请提交成功')
    form.reason = ''
    form.startTime = ''
    form.endTime = ''
    form.applyType = ''
    await load()
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>
