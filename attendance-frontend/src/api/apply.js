import request from './request'

export const applyAttendance = (data) => request.post('/apply', data)
export const myApplies = () => request.get('/apply/my')
export const pendingApplies = (params) => request.get('/apply/pending', { params })
export const approveApply = (id, data) => request.put(`/apply/approve/${id}`, data)
