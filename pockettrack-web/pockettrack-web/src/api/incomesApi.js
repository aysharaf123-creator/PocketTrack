import client from './client'

export const listIncomes   = (page=0, size=10) => client.get(`/incomes?page=${page}&size=${size}`).then(r => r.data)
export const createIncome  = (data)            => client.post('/incomes', data).then(r => r.data)
export const updateIncome  = (id, data)        => client.put(`/incomes/${id}`, data).then(r => r.data)
export const deleteIncome  = (id)              => client.delete(`/incomes/${id}`)