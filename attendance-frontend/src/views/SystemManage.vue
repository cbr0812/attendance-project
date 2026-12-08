<template>
  <el-card header="账号与角色管理">
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="账号" />
      <el-table-column label="角色">
        <template #default="{ row }">{{ (row.roles || []).map(roleText).join('、') || '未分配' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'danger' : 'success'">{{ row.status === 0 ? '禁用' : '启用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280">
        <template #default="{ row }">
          <el-button size="small" @click="openReset(row)">重置密码</el-button>
          <el-button size="small" @click="toggleStatus(row)">{{ row.status === 0 ? '启用' : '禁用' }}</el-button>
          <el-button size="small" type="primary" @click="openRoles(row)">分配角色</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="rolesVisible" title="分配角色" width="420px">
    <el-checkbox-group v-model="selectedRoleIds">
      <el-checkbox v-for="r in allRoles" :key="r.id" :value="r.id" :label="r.id">
        {{ r.name }}
      </el-checkbox>
    </el-checkbox-group>
    <template #footer>
      <el-button @click="rolesVisible = false">取消</el-button>
      <el-button type="primary" @click="saveRoles">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listUsers, resetPassword, toggleUserStatus, assignRoles } from '../api/user'

const list = ref([])
const rolesVisible = ref(false)
const selectedRoleIds = ref([])
const currentUser = ref(null)

const allRoles = [
  { id: 1, code: 'ROLE_EMPLOYEE', name: '员工' },
  { id: 2, code: 'ROLE_DEPT_MANAGER', name: '部门主管' },
  { id: 3, code: 'ROLE_HR', name: '系统管理员' },
]

function roleText(code) {
  return allRoles.find((r) => r.code === code)?.name || code
}

async function load() {
  list.value = await listUsers()
}

async function openReset(row) {
  let value = ''
  try {
    const res = await ElMessageBox.prompt('输入新密码（至少 6 位）', `重置「${row.username}」的密码`, {
      inputType: 'password',
      inputValidator: (v) => (v && v.length >= 6) || '密码至少 6 位',
    })
    value = res.value
  } catch {
    return
  }
  await resetPassword(row.id, { newPassword: value })
  ElMessage.success('密码已重置')
}

async function toggleStatus(row) {
  const target = row.status === 0 ? 1 : 0
  await toggleUserStatus(row.id, { status: target })
  ElMessage.success(target === 1 ? '已启用' : '已禁用')
  load()
}

function openRoles(row) {
  currentUser.value = row
  const codeSet = new Set(row.roles || [])
  selectedRoleIds.value = allRoles.filter((r) => codeSet.has(r.code)).map((r) => r.id)
  rolesVisible.value = true
}

async function saveRoles() {
  await assignRoles(currentUser.value.id, { roleIds: selectedRoleIds.value })
  ElMessage.success('角色已更新')
  rolesVisible.value = false
  load()
}

onMounted(load)
</script>
