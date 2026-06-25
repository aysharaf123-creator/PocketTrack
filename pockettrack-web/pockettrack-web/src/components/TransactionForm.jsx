import { useState } from 'react'
import { Input } from './ui/Input'
import { Select } from './ui/Select'
import { Button } from './ui/Button'
import { EXPENSE_CATEGORIES, INCOME_CATEGORIES, T } from '../utils/constants'
import { today } from '../utils/formatters'

export function TransactionForm({ type, initial, onSave, onClose }) {
  const [form, setForm] = useState({
    amount:      initial?.amount      || '',
    description: initial?.description || '',
    category:    initial?.category    || '',
    date:        initial?.date        || today(),
  })
  const [errors,  setErrors]  = useState({})
  const [loading, setLoading] = useState(false)

  const cats  = type === 'expense' ? EXPENSE_CATEGORIES : INCOME_CATEGORIES
  const color = type === 'expense' ? T.expense : T.income
  const label = type === 'expense' ? 'Expense' : 'Income'
  const set   = (k) => (e) => setForm(f => ({ ...f, [k]: e.target.value }))

  const validate = () => {
    const e = {}
    if (!form.amount || isNaN(form.amount) || Number(form.amount) <= 0) e.amount = 'Enter a valid amount > 0'
    if (!form.description.trim()) e.description = 'Description is required'
    if (!form.date) e.date = 'Date is required'
    setErrors(e)
    return !Object.keys(e).length
  }

  const submit = async () => {
    if (!validate()) return
    setLoading(true)
    try {
      await onSave({ ...form, amount: parseFloat(form.amount) })
      onClose()
    } catch (err) {
      setErrors({ general: String(err) })
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      {errors.general && (
        <div style={{ background:'#FEF2F2', border:`1px solid ${T.expense}`, borderRadius:10, padding:'10px 14px', marginBottom:16, fontSize:13, color:T.expense }}>
          {errors.general}
        </div>
      )}
      <Input label="Amount (₹)" type="number" min="0.01" step="0.01"
        value={form.amount} onChange={set('amount')} placeholder="0.00" error={errors.amount} />
      <Input label="Description" value={form.description} onChange={set('description')}
        placeholder="What was this for?" error={errors.description} />
      <Select label="Category" options={cats} value={form.category} onChange={set('category')} />
      <Input label="Date" type="date" value={form.date} onChange={set('date')} error={errors.date} />
      <div style={{ display:'flex', gap:10, marginTop:8 }}>
        <Button variant="secondary" style={{ flex:1 }} onClick={onClose}>Cancel</Button>
        <Button style={{ flex:1, background:color, border:'none' }} loading={loading} onClick={submit}>
          {initial ? 'Update' : 'Add'} {label}
        </Button>
      </div>
    </div>
  )
}