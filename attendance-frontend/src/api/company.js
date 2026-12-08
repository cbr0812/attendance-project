import request from './request'

export const getCompany = () => request.get('/company')
export const updateCompany = (data) => request.put('/company', data)
