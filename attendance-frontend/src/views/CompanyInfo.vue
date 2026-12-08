<template>
  <el-card header="公司信息">
    <el-form :model="form" label-width="100px" style="max-width: 520px">
      <el-form-item label="公司名称">
        <el-input v-model="form.name" :disabled="!auth.hasPerm('company:manage')" />
      </el-form-item>
      <el-form-item label="公司简称">
        <el-input v-model="form.shortName" :disabled="!auth.hasPerm('company:manage')" />
      </el-form-item>
      <el-form-item label="地址">
        <el-input v-model="form.address" :disabled="!auth.hasPerm('company:manage')" />
      </el-form-item>
      <el-form-item label="联系电话">
        <el-input v-model="form.phone" :disabled="!auth.hasPerm('company:manage')" />
      </el-form-item>
      <el-form-item label="邮箱">
        <el-input v-model="form.email" :disabled="!auth.hasPerm('company:manage')" />
      </el-form-item>
      <el-form-item label="简介">
        <el-input v-model="form.description" type="textarea" :rows="3" :disabled="!auth.hasPerm('company:manage')" />
      </el-form-item>
      <el-button v-if="auth.hasPerm('company:manage')" type="primary" :loading="saving" @click="save">保存</el-button>
    </el-form>
  </el-card>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import { getCompany, updateCompany } from '../api/company'

const auth = useAuthStore()
const saving = ref(false)
const form = reactive({ name: '', shortName: '', address: '', phone: '', email: '', description: '' })

async function load() {
  const c = await getCompany()
  Object.assign(form, {
    name: c.name,
    shortName: c.shortName,
    address: c.address,
    phone: c.phone,
    email: c.email,
    description: c.description,
  })
}

async function save() {
  saving.value = true
  try {
    await updateCompany({ ...form })
    ElMessage.success('保存成功')
    await load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>
