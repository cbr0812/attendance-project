<template>
  <div>
    <el-card header="我的信息">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="姓名">{{ employee.name }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ genderText }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ employee.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ employee.email || '-' }}</el-descriptions-item>
        <el-descriptions-item label="部门ID">{{ employee.departmentId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="职位">{{ employee.position || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入职日期">{{ employee.hireDate || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card header="编辑信息" style="margin-top: 16px">
      <el-form :model="form" label-width="80px" style="max-width: 520px">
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
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </el-form>
    </el-card>

    <el-card header="人脸底图录入" style="margin-top: 16px">
      <p class="tip">上传本人清晰正面照，用于人脸打卡 1:1 比对。</p>
      <el-upload
        :auto-upload="false"
        :show-file-list="false"
        accept="image/*"
        :on-change="handleFaceFile"
      >
        <el-button>选择人脸照片</el-button>
      </el-upload>
      <img v-if="facePhoto" :src="facePhoto" class="preview" />
      <div style="margin-top: 8px">
        <el-button type="primary" :loading="faceLoading" :disabled="!facePhoto" @click="handleRegisterFace">
          录入人脸底图
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMe, updateMe, registerFace } from '../api/employee'

const employee = ref({})
const form = reactive({ name: '', gender: 0, phone: '', email: '' })
const facePhoto = ref('')
const saving = ref(false)
const faceLoading = ref(false)

const genderText = computed(() => {
  return { 0: '未知', 1: '男', 2: '女' }[employee.value.gender] || '-'
})

onMounted(loadMe)

async function loadMe() {
  const data = await getMe()
  employee.value = data
  form.name = data.name
  form.gender = data.gender ?? 0
  form.phone = data.phone
  form.email = data.email
}

async function handleSave() {
  saving.value = true
  try {
    await updateMe({ ...form })
    ElMessage.success('保存成功')
    await loadMe()
  } finally {
    saving.value = false
  }
}

function handleFaceFile(file) {
  const reader = new FileReader()
  reader.onload = (e) => {
    facePhoto.value = e.target.result
  }
  reader.readAsDataURL(file.raw)
}

async function handleRegisterFace() {
  faceLoading.value = true
  try {
    await registerFace({ photo: facePhoto.value })
    ElMessage.success('人脸底图录入成功')
  } finally {
    faceLoading.value = false
  }
}
</script>

<style scoped>
.tip {
  color: #888;
  font-size: 13px;
  margin-bottom: 8px;
}
.preview {
  margin-top: 8px;
  max-width: 160px;
  max-height: 160px;
  display: block;
}
</style>
