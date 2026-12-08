import request from './request'

export const getRule = () => request.get('/rule')
export const updateRule = (data) => request.put('/rule', data)
