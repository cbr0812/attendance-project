import request from './request'

export const mySalary = (params) => request.get('/salary/my', { params })
export const listSalary = (params) => request.get('/salary/list', { params })
export const createSalary = (data) => request.post('/salary', data)
export const deleteSalary = (id) => request.delete(`/salary/${id}`)
