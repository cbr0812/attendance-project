import request from './request'

export const dictItems = (code) => request.get(`/dict/items/${code}`)
export const listDictTypes = () => request.get('/dict/types')
export const createDictType = (data) => request.post('/dict/type', data)
export const updateDictType = (id, data) => request.put(`/dict/type/${id}`, data)
export const deleteDictType = (id) => request.delete(`/dict/type/${id}`)
export const createDictItem = (data) => request.post('/dict/item', data)
export const updateDictItem = (id, data) => request.put(`/dict/item/${id}`, data)
export const deleteDictItem = (id) => request.delete(`/dict/item/${id}`)
