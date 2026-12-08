<template>
  <div>
    <el-card header="字典类型">
      <el-button v-if="auth.hasPerm('dict:manage')" type="primary" size="small" style="margin-bottom: 12px" @click="openType()">
        新增类型
      </el-button>
      <el-table :data="types" border highlight-current-row @current-change="selectType">
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="code" label="编码" />
        <el-table-column v-if="auth.hasPerm('dict:manage')" label="操作" width="130">
          <template #default="{ row }">
            <el-button size="small" @click="openType(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="removeType(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card :header="currentType ? `字典项：${currentType.name}` : '字典项（请选择上方类型）'" style="margin-top: 16px">
      <el-button v-if="auth.hasPerm('dict:manage') && currentType" type="primary" size="small" style="margin-bottom: 12px" @click="openItem()">
        新增字典项
      </el-button>
      <el-table :data="items" border>
        <el-table-column prop="label" label="标签" />
        <el-table-column prop="value" label="值" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="enabled" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.enabled === 0 ? 'danger' : 'success'">{{ row.enabled === 0 ? '停用' : '启用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="auth.hasPerm('dict:manage')" label="操作" width="130">
          <template #default="{ row }">
            <el-button size="small" @click="openItem(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="removeItem(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>

  <el-dialog v-model="typeDialog" :title="typeForm.id ? '编辑类型' : '新增类型'" width="420px">
    <el-form :model="typeForm" label-width="80px">
      <el-form-item label="编码"><el-input v-model="typeForm.code" :disabled="!!typeForm.id" /></el-form-item>
      <el-form-item label="名称"><el-input v-model="typeForm.name" /></el-form-item>
      <el-form-item label="备注"><el-input v-model="typeForm.remark" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="typeDialog = false">取消</el-button>
      <el-button type="primary" @click="saveType">保存</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="itemDialog" :title="itemForm.id ? '编辑字典项' : '新增字典项'" width="420px">
    <el-form :model="itemForm" label-width="80px">
      <el-form-item label="标签"><el-input v-model="itemForm.label" /></el-form-item>
      <el-form-item label="值"><el-input v-model="itemForm.value" /></el-form-item>
      <el-form-item label="排序"><el-input-number v-model="itemForm.sort" :min="0" /></el-form-item>
      <el-form-item label="启用"><el-switch v-model="itemForm.enabled" :active-value="1" :inactive-value="0" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="itemDialog = false">取消</el-button>
      <el-button type="primary" @click="saveItem">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import {
  listDictTypes, createDictType, updateDictType, deleteDictType,
  createDictItem, updateDictItem, deleteDictItem, dictItems,
} from '../api/dict'

const auth = useAuthStore()
const types = ref([])
const items = ref([])
const currentType = ref(null)

const typeDialog = ref(false)
const typeForm = reactive({ id: null, code: '', name: '', remark: '' })
const itemDialog = ref(false)
const itemForm = reactive({ id: null, typeId: null, label: '', value: '', sort: 0, enabled: 1 })

async function loadTypes() {
  types.value = await listDictTypes()
}

function selectType(row) {
  if (!row) return
  currentType.value = row
  loadItems()
}

async function loadItems() {
  if (!currentType.value) return
  items.value = await dictItems(currentType.value.code)
}

function openType(row) {
  Object.assign(typeForm, row ? { id: row.id, code: row.code, name: row.name, remark: row.remark } : { id: null, code: '', name: '', remark: '' })
  typeDialog.value = true
}

async function saveType() {
  if (typeForm.id) {
    await updateDictType(typeForm.id, { code: typeForm.code, name: typeForm.name, remark: typeForm.remark })
  } else {
    await createDictType({ code: typeForm.code, name: typeForm.name, remark: typeForm.remark })
  }
  ElMessage.success('保存成功')
  typeDialog.value = false
  loadTypes()
}

async function removeType(row) {
  try {
    await ElMessageBox.confirm(`确认删除类型「${row.name}」及其所有字典项？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await deleteDictType(row.id)
  ElMessage.success('删除成功')
  if (currentType.value?.id === row.id) {
    currentType.value = null
    items.value = []
  }
  loadTypes()
}

function openItem(row) {
  Object.assign(itemForm, row ? { id: row.id, typeId: row.typeId, label: row.label, value: row.value, sort: row.sort ?? 0, enabled: row.enabled ?? 1 } : { id: null, typeId: currentType.value.id, label: '', value: '', sort: 0, enabled: 1 })
  itemDialog.value = true
}

async function saveItem() {
  if (itemForm.id) {
    await updateDictItem(itemForm.id, { typeId: itemForm.typeId, label: itemForm.label, value: itemForm.value, sort: itemForm.sort, enabled: itemForm.enabled })
  } else {
    await createDictItem({ typeId: itemForm.typeId, label: itemForm.label, value: itemForm.value, sort: itemForm.sort, enabled: itemForm.enabled })
  }
  ElMessage.success('保存成功')
  itemDialog.value = false
  loadItems()
}

async function removeItem(row) {
  try {
    await ElMessageBox.confirm(`确认删除字典项「${row.label}」？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await deleteDictItem(row.id)
  ElMessage.success('删除成功')
  loadItems()
}

onMounted(loadTypes)
</script>
