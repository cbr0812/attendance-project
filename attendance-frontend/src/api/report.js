import axios from 'axios'
import request from './request'

export const deptRate = (params) => request.get('/report/dept-rate', { params })

/** 导出 CSV（走原生 axios 处理二进制下载，绕过统一解包拦截器）。 */
export const exportReport = async (month) => {
  const token = localStorage.getItem('token')
  const res = await axios.get('/api/report/export', {
    params: { month },
    responseType: 'blob',
    headers: { Authorization: `Bearer ${token}` },
  })
  const url = URL.createObjectURL(res.data)
  const a = document.createElement('a')
  a.href = url
  a.download = `attendance-${month}.csv`
  document.body.appendChild(a)
  a.click()
  a.remove()
  URL.revokeObjectURL(url)
}
