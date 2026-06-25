import { useState } from 'react'
import { useTransactions } from '../hooks/useTransactions'
import { TransactionForm } from '../components/TransactionForm'
import { TransactionTable } from '../components/TransactionTable'
import { Modal } from '../components/ui/Modal'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { Toast } from '../components/ui/Toast'
import { Spinner } from '../components/ui/Spinner'
import { PageHeader } from '../components/ui/PageHeader'
import { T } from '../utils/constants'

export function TransactionsPage({ type }) {
  const { items, total, page, loading, load, create, update, remove } = useTransactions(type)
  const [modal, setModal] = useState(null)
  const [toast, setToast] = useState(null)

  const color = type === 'expense' ? T.expense : T.income
  const label = type === 'expense' ? 'Expense' : 'Income'
  const PAGE_SIZE = 10
  const totalPages = Math.ceil(total / PAGE_SIZE)

  const handleSave = async (form) => {
    try {
      if (modal === 'add') await create(form)
      else await update(modal.id, form)
      setModal(null)
      setToast({ msg: `${label} ${modal === 'add' ? 'added' : 'updated'}!`, type:'success' })
    } catch (err) {
      throw err
    }
  }

  const handleDelete = async (id) => {
    if (!window.confirm(`Delete this ${label.toLowerCase()}?`)) return
    try {
      await remove(id)
      setToast({ msg:`${label} deleted`, type:'success' })
    } catch (e) {
      setToast({ msg:String(e), type:'error' })
    }
  }

  return (
    <div>
      <PageHeader
        title={`${label}s`}
        subtitle={`${total} total record${total !== 1 ? 's' : ''}`}
        action={
          <Button onClick={() => setModal('add')} style={{ background:color, border:'none' }}>
            + Add {label}
          </Button>
        }
      />

      {loading ? (
        <div style={{ display:'flex', justifyContent:'center', paddingTop:64 }}><Spinner size={32}/></div>
      ) : items.length === 0 ? (
        <Card style={{ textAlign:'center', padding:'56px 24px' }}>
          <div style={{ fontSize:46, marginBottom:14 }}>{type==='expense' ? '💸' : '💵'}</div>
          <p style={{ color:T.muted, margin:'0 0 16px', fontSize:15 }}>No {label.toLowerCase()}s yet.</p>
          <Button onClick={() => setModal('add')} style={{ background:color, border:'none' }}>+ Add {label}</Button>
        </Card>
      ) : (
        <>
          <Card style={{ padding:0, overflow:'hidden' }}>
            <TransactionTable items={items} type={type} onEdit={setModal} onDelete={handleDelete}/>
          </Card>

          {totalPages > 1 && (
            <div style={{ display:'flex', justifyContent:'center', alignItems:'center', gap:12, marginTop:20 }}>
              <Button variant="secondary" onClick={() => load(page-1)} disabled={page===0} style={{ padding:'8px 18px' }}>← Prev</Button>
              <span style={{ fontSize:13, color:T.muted }}>Page {page+1} of {totalPages}</span>
              <Button variant="secondary" onClick={() => load(page+1)} disabled={page>=totalPages-1} style={{ padding:'8px 18px' }}>Next →</Button>
            </div>
          )}
        </>
      )}

      <Modal open={modal!==null} onClose={() => setModal(null)} title={modal==='add' ? `Add ${label}` : `Edit ${label}`}>
        {modal !== null && (
          <TransactionForm type={type} initial={modal!=='add' ? modal : null} onSave={handleSave} onClose={() => setModal(null)}/>
        )}
      </Modal>

      {toast && <Toast {...toast} onClose={() => setToast(null)}/>}
    </div>
  )
}