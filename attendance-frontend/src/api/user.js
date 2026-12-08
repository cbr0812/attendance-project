import request from './request'

export const listUsers = () => request.get('/user/list')
export const resetPassword = (id, data) => request.put(`/user/${id}/password`, data)
export const toggleUserStatus = (id, params) => request.put(`/user/${id}/status`, null, { params })
export const assignRoles = (id, data) => request.put(`/user/${id}/roles`, data)
