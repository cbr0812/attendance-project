import request from './request'

export const listShifts = (params) => request.get('/shift/list', { params })
export const createShift = (data) => request.post('/shift', data)
export const deleteShift = (id) => request.delete(`/shift/${id}`)
