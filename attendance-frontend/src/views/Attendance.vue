<template>
  <div>
    <el-card header="考勤打卡">
      <el-radio-group v-model="clockType" style="margin-bottom: 16px">
        <el-radio-button value="CHECK_IN">上班打卡</el-radio-button>
        <el-radio-button value="CHECK_OUT">下班打卡</el-radio-button>
      </el-radio-group>

      <div class="check-area">
        <div class="box">
          <h4>位置</h4>
          <p class="hint">当前位置：{{ locationText || '未获取' }}</p>
          <el-input v-model="address" placeholder="定位失败时可手动填写地址" style="margin-bottom: 8px" />
          <el-button @click="getLocation">获取定位</el-button>
        </div>
        <div class="box">
          <h4>人脸采集（选填）</h4>
          <video ref="videoRef" autoplay playsinline class="video"></video>
          <canvas ref="canvasRef" style="display: none"></canvas>
          <div class="face-actions">
            <el-button @click="openCamera">开启摄像头</el-button>
            <el-button @click="capturePhoto">拍照</el-button>
            <el-upload :auto-upload="false" :show-file-list="false" accept="image/*" :on-change="handleFaceFile">
              <el-button>上传照片</el-button>
            </el-upload>
          </div>
          <img v-if="photo" :src="photo" class="preview" />
          <p class="hint">未录入人脸底图时可跳过，仅按位置打卡（来源为手动）。</p>
        </div>
      </div>
      <el-button
        type="primary"
        size="large"
        class="check-btn"
        :loading="checking"
        @click="handleCheck"
      >
        {{ clockType === 'CHECK_IN' ? '上班打卡' : '下班打卡' }}
      </el-button>
    </el-card>

    <el-card header="今日打卡记录" style="margin-top: 16px">
      <el-descriptions v-if="todayRecord" :column="3" border>
        <el-descriptions-item label="上班时间">{{ todayRecord.checkInTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="下班时间">{{ todayRecord.checkOutTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ todayRecord.status }}</el-descriptions-item>
      </el-descriptions>
      <el-empty v-else description="今日暂无打卡记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { checkAttendance, myRecords } from '../api/attendance'

const clockType = ref('CHECK_IN')
const address = ref('')
const latitude = ref(null)
const longitude = ref(null)
const photo = ref('')
const videoRef = ref()
const canvasRef = ref()
const checking = ref(false)
const todayRecord = ref(null)
let stream = null

const locationText = computed(() => {
  if (latitude.value != null && longitude.value != null) {
    return `${latitude.value}, ${longitude.value}`
  }
  return address.value || ''
})

function formatDate(d) {
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}
function currentMonth() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
}

function getLocation() {
  if (!navigator.geolocation) {
    ElMessage.warning('浏览器不支持定位，请手动填写地址')
    return
  }
  navigator.geolocation.getCurrentPosition(
    (pos) => {
      latitude.value = pos.coords.latitude
      longitude.value = pos.coords.longitude
      ElMessage.success('定位成功')
    },
    () => {
      ElMessage.warning('定位失败，请手动填写地址')
    }
  )
}

async function openCamera() {
  try {
    stream = await navigator.mediaDevices.getUserMedia({ video: true })
    videoRef.value.srcObject = stream
  } catch {
    ElMessage.warning('无法打开摄像头，请使用上传照片')
  }
}

function capturePhoto() {
  const video = videoRef.value
  const canvas = canvasRef.value
  if (!video || !video.videoWidth) {
    ElMessage.warning('请先开启摄像头')
    return
  }
  canvas.width = video.videoWidth
  canvas.height = video.videoHeight
  canvas.getContext('2d').drawImage(video, 0, 0, canvas.width, canvas.height)
  photo.value = canvas.toDataURL('image/jpeg')
}

function handleFaceFile(file) {
  const reader = new FileReader()
  reader.onload = (e) => {
    photo.value = e.target.result
  }
  reader.readAsDataURL(file.raw)
}

async function handleCheck() {
  if (!locationText.value && !address.value) {
    ElMessage.warning('请先获取定位或填写地址')
    return
  }
  checking.value = true
  try {
    const record = await checkAttendance({
      clockType: clockType.value,
      source: photo.value ? 'FACE' : 'MANUAL',
      latitude: latitude.value,
      longitude: longitude.value,
      address: address.value,
      photo: photo.value || null,
    })
    todayRecord.value = record
    ElMessage.success('打卡成功')
    await loadTodayRecord()
  } finally {
    checking.value = false
  }
}

async function loadTodayRecord() {
  const list = await myRecords({ month: currentMonth() })
  const today = formatDate(new Date())
  todayRecord.value = list.find((r) => r.workDate === today) || null
}

onMounted(loadTodayRecord)
onBeforeUnmount(() => {
  if (stream) stream.getTracks().forEach((t) => t.stop())
})
</script>

<style scoped>
.check-area {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
}
.box {
  flex: 1;
  min-width: 260px;
}
.hint {
  color: #666;
  font-size: 13px;
}
.video {
  width: 100%;
  max-width: 280px;
  height: 200px;
  background: #000;
  border-radius: 4px;
}
.face-actions {
  margin-top: 8px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
.preview {
  margin-top: 8px;
  max-width: 160px;
  max-height: 160px;
  display: block;
}
.check-btn {
  margin-top: 20px;
  width: 200px;
}
</style>
