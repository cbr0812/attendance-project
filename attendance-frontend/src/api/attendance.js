import request from './request'

export const checkAttendance = (data) => request.post('/attendance/check', data)
export const myRecords = (params) => request.get('/attendance/my-records', { params })
export const mySummary = (params) => request.get('/attendance/summary', { params })
export const allSummary = (params) => request.get('/attendance/all', { params })
export const deptSummary = (params) => request.get('/attendance/dept', { params })
export const employeeReport = (params) => request.get('/attendance/report', { params })
