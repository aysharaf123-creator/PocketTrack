import { useState, useEffect, useCallback } from 'react'
import { listExpenses, createExpense, updateExpense, deleteExpense } from '../api/expensesApi'
import { listIncomes,  createIncome,  updateIncome,  deleteIncome  } from '../api/incomesApi'

export function useTransactions(type) {
  const [items,   setItems]   = useState([])
  const [total,   setTotal]   = useState(0)
  const [page,    setPage]    = useState(0)
  const [loading, setLoading] = useState(true)
  const [error,   setError]   = useState(null)

  const isExpense = type === 'expense'
  const listFn    = isExpense ? listExpenses : listIncomes
  const createFn  = isExpense ? createExpense : createIncome
  const updateFn  = isExpense ? updateExpense : updateIncome
  const deleteFn  = isExpense ? deleteExpense : deleteIncome

  const load = useCallback(async (p = 0) => {
    setLoading(true)
    setError(null)
    try {
      const res = await listFn(p, 10)
      setItems(res.content || [])
      setTotal(res.totalElements || 0)
      setPage(p)
    } catch (e) {
      setError(e)
    } finally {
      setLoading(false)
    }
  }, [type])

  useEffect(() => { load(0) }, [load])

  const create = async (data) => { await createFn(data); await load(page) }
  const update = async (id, data) => { await updateFn(id, data); await load(page) }
  const remove = async (id) => { await deleteFn(id); await load(page) }

  return { items, total, page, loading, error, load, create, update, remove }
}