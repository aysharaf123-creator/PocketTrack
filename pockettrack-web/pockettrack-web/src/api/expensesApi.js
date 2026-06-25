import client from './client'

export const listExpenses   = (page=0, size=10) => client.get(`/expenses?page=${page}&size=${size}`).then(r => r.data)
export const createExpense  = (data)            => client.post('/expenses', data).then(r => r.data)
export const updateExpense  = (id, data)        => client.put(`/expenses/${id}`, data).then(r => r.data)
export const deleteExpense  = (id)              => client.delete(`/expenses/${id}`)