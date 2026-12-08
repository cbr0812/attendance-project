<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="keyword" placeholder="按姓名搜索" style="width: 180px" clearable @change="load" />
        <el-input v-model="departmentId" placeholder="部门ID" style="width: 120px" clearable @change="load" />
        <el-button type="primary" @click="openCreate">新增员工</el-button>
      </div>
      <el-table :data="list" border>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="70">
          <template #default="{ row }">{{ genderText(row.gender) }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="电话" />
        <el-table-column prop="email" label="邮箱" show-overflow-tooltip />
        <el-table-column prop="departmentId" label="部门ID" width="90" />
        <el-table-column prop="position" label="职位" />
        <el-table-column prop="hireDate" label="入职日期" width="110" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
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

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑员工' : '新增员工'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="关联用户ID">
          <el-input v-model="form.userId" placeholder="可选，关联登录账号" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
            <el-radio :value="0">未知</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="部门ID">
          <el-input v-model="form.departmentId" placeholder="数字，可选" />
        </el-form-item>
        <el-form-item label="职位">
          <el-input v-model="form.position" />
        </el-form-item>
        <el-form-item label="入职日期">
          <el-date-picker v-model="form.hireDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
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
import { getEmployeeList, createEmployee, updateEmployee, deleteEmployee } from '../api/employee'

const list = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const keyword = ref('')
const departmentId = ref('')

const dialogVisible = ref(false)
const editing = ref(false)
const editingId = ref(null)
const saving = ref(false)
const form = reactive({ userId: '', name: '', gender: 1, phone: '', email: '', departmentId: '', position: '', hireDate: '' })

function genderText(g) {
  return { 0: '未知', 1: '男', 2: '女' }[g] || '-'
}

async function load() {
  const data = await getEmployeeList({
    page: page.value,
    size: size.value,
    keyword: keyword.value || undefined,
    departmentId: departmentId.value ? Number(departmentId.value) : undefined,
  })
  list.value = data.records
  total.value = data.total
}

function resetForm() {
  Object.assign(form, { userId: '', name: '', gender: 1, phone: '', email: '', departmentId: '', position: '', hireDate: '' })
}

function openCreate() {
  editing.value = false
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row) {
  editing.value = true
  editingId.value = row.id
  Object.assign(form, {
    userId: row.userId ?? '',
    name: row.name,
    gender: row.gender ?? 1,
    phone: row.phone,
    email: row.email,
    departmentId: row.departmentId ?? '',
    position: row.position,
    hireDate: row.hireDate,
  })
  dialogVisible.value = true
}

async function handleSave() {
  const payload = {
    userId: form.userId ? Number(form.userId) : null,
    name: form.name,
    gender: form.gender,
    phone: form.phone,
    email: form.email,
    departmentId: form.departmentId ? Number(form.departmentId) : null,
    position: form.position,
    hireDate: form.hireDate,
  }
  saving.value = true
  try {
    if (editingId.value) {
      await updateEmployee(editingId.value, payload)
    } else {
      await createEmployee(payload)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确认删除员工「${row.name}」？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await deleteEmployee(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}
</style>
