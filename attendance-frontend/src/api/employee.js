import request from './request'

export const getMe = () => request.get('/employee/me')
export const updateMe = (data) => request.put('/employee/me', data)
export const registerFace = (data) => request.post('/employee/me/face', data)
export const getEmployeeList = (params) => request.get('/employee/list', { params })
export const createEmployee = (data) => request.post('/employee', data)
export const updateEmployee = (id, data) => request.put(`/employee/${id}`, data)
export const deleteEmployee = (id) => request.delete(`/employee/${id}`)
