<template>
  <el-card header="考勤规则配置">
    <el-form :model="form" label-width="160px" style="max-width: 560px">
      <el-form-item label="规则名称">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="上班时间">
        <el-time-picker v-model="form.checkInTime" value-format="HH:mm:ss" placeholder="上班时间" />
      </el-form-item>
      <el-form-item label="下班时间">
        <el-time-picker v-model="form.checkOutTime" value-format="HH:mm:ss" placeholder="下班时间" />
      </el-form-item>
      <el-form-item label="迟到宽限（分钟）">
        <el-input-number v-model="form.lateGraceMinutes" :min="0" />
      </el-form-item>
      <el-form-item label="早退宽限（分钟）">
        <el-input-number v-model="form.earlyLeaveMinutes" :min="0" />
      </el-form-item>
      <el-form-item label="加班工资系数">
        <el-input-number v-model="form.overtimeFactor" :min="1" :step="0.1" :precision="2" />
      </el-form-item>
      <el-form-item label="旷工判定（迟到超 N 分钟）">
        <el-input-number v-model="form.absentMinutes" :min="0" />
      </el-form-item>
      <el-form-item label="启用">
        <el-switch v-model="form.enabled" :active-value="1" :inactive-value="0" />
      </el-form-item>
      <el-button type="primary" :loading="saving" @click="save">保存</el-button>
    </el-form>
  </el-card>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getRule, updateRule } from '../api/rule'

const form = reactive({
  name: '',
  checkInTime: '09:00:00',
  checkOutTime: '18:00:00',
  lateGraceMinutes: 0,
  earlyLeaveMinutes: 0,
  overtimeFactor: 1.5,
  absentMinutes: 60,
  enabled: 1,
})
const saving = ref(false)

async function load() {
  const r = await getRule()
  Object.assign(form, {
    name: r.name,
    checkInTime: r.checkInTime,
    checkOutTime: r.checkOutTime,
    lateGraceMinutes: r.lateGraceMinutes ?? 0,
    earlyLeaveMinutes: r.earlyLeaveMinutes ?? 0,
    overtimeFactor: Number(r.overtimeFactor ?? 1.5),
    absentMinutes: r.absentMinutes ?? 0,
    enabled: r.enabled ?? 1,
  })
}

async function save() {
  saving.value = true
  try {
    await updateRule({ ...form })
    ElMessage.success('保存成功')
    await load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>
