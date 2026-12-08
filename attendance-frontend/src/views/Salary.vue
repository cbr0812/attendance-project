<template>
  <div>
    <el-card :header="auth.hasPerm('salary:manage') ? '考勤扣款管理（全部员工）' : '我的考勤扣款'">
      <div class="toolbar">
        <el-date-picker
          v-model="month"
          type="month"
          placeholder="选择月份"
          value-format="YYYY-MM"
          clearable
          @change="load"
        />
        <el-button v-if="auth.hasPerm('salary:manage')" type="primary" @click="openCreate">新增/调整扣款</el-button>
      </div>
      <el-table :data="list" border stripe>
        <el-table-column v-if="auth.hasPerm('salary:manage')" prop="employeeId" label="员工ID" width="90" />
        <el-table-column prop="month" label="月份" width="100" />
        <el-table-column prop="deduction" label="考勤扣款（元）" width="140">
          <template #default="{ row }">
            <span class="deduction">{{ Number(row.deduction).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="扣款原因" show-overflow-tooltip />
        <el-table-column v-if="auth.hasPerm('salary:manage')" label="操作" width="90">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新增/调整考勤扣款" width="480px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="员工ID">
          <el-input v-model="form.employeeId" placeholder="数字" />
        </el-form-item>
        <el-form-item label="月份">
          <el-date-picker v-model="form.month" type="month" value-format="YYYY-MM" style="width: 100%" />
        </el-form-item>
        <el-form-item label="考勤扣款（元）">
          <el-input-number v-model="form.deduction" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="扣款原因">
          <el-input v-model="form.remark" placeholder="如：迟到2次、旷工1次" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import { mySalary, listSalary, createSalary, deleteSalary } from '../api/salary'

const auth = useAuthStore()
const month = ref('')
const list = ref([])
const dialogVisible = ref(false)
const saving = ref(false)
const form = reactive({ employeeId: '', month: '', deduction: 0, remark: '' })

async function load() {
  if (auth.hasPerm('salary:manage')) {
    list.value = await listSalary({ month: month.value || undefined })
  } else {
    list.value = await mySalary({ month: month.value || undefined })
  }
}

function openCreate() {
  Object.assign(form, { employeeId: '', month: month.value || '', deduction: 0, remark: '' })
  dialogVisible.value = true
}

async function handleSave() {
  saving.value = true
  try {
    await createSalary({
      employeeId: Number(form.employeeId),
      month: form.month,
      deduction: form.deduction,
      remark: form.remark,
    })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确认删除该扣款记录？', '提示', { type: 'warning' })
  } catch {
    return
  }
  await deleteSalary(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
.deduction {
  color: #f56c6c;
  font-weight: 600;
}
</style>
