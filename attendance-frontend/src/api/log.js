import request from './request'

export const listLogs = (params) => request.get('/log/list', { params })
export const clearLogs = () => request.delete('/log/clear')
