import { Badge } from './ui/Badge'
import { T } from '../utils/constants'
import { formatCurrency, formatDate } from '../utils/formatters'

export function TransactionTable({ items, type, onEdit, onDelete }) {
  const color = type === 'expense' ? T.expense : T.income

  return (
    <div style={{ overflowX:'auto' }}>
      <table style={{ width:'100%', borderCollapse:'collapse' }}>
        <thead>
          <tr style={{ borderBottom:`2px solid ${T.border}` }}>
            {['Description','Category','Date','Amount','Actions'].map(h => (
              <th key={h} style={{
                padding:'10px 16px', textAlign: h==='Amount'||h==='Actions' ? 'right' : 'left',
                fontSize:11, fontWeight:700, color:T.muted, letterSpacing:0.6, textTransform:'uppercase',
              }}>{h}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {items.map((item) => (
            <tr key={item.id}
              style={{ borderBottom:`1px solid ${T.border}`, transition:'background 0.1s' }}
              onMouseEnter={e => e.currentTarget.style.background=T.paper}
              onMouseLeave={e => e.currentTarget.style.background='transparent'}
            >
              <td style={{ padding:'14px 16px', fontSize:14, fontWeight:600, color:T.ink, maxWidth:220, overflow:'hidden', textOverflow:'ellipsis', whiteSpace:'nowrap' }}>
                {item.description}
              </td>
              <td style={{ padding:'14px 16px' }}>
                {item.category
                  ? <Badge label={item.category} color={color}/>
                  : <span style={{ color:T.muted, fontSize:12 }}>—</span>}
              </td>
              <td style={{ padding:'14px 16px', fontSize:12, color:T.muted, whiteSpace:'nowrap' }}>
                {formatDate(item.date)}
              </td>
              <td style={{ padding:'14px 16px', textAlign:'right', fontSize:14, fontWeight:700, color, whiteSpace:'nowrap' }}>
                {formatCurrency(item.amount)}
              </td>
              <td style={{ padding:'14px 16px', textAlign:'right' }}>
                <div style={{ display:'flex', gap:6, justifyContent:'flex-end' }}>
                  <button onClick={() => onEdit(item)}
                    style={{ background:'#EEF2FF', border:'none', borderRadius:7, padding:'5px 9px', cursor:'pointer', fontSize:13 }}>✏️</button>
                  <button onClick={() => onDelete(item.id)}
                    style={{ background:'#FEF2F2', border:'none', borderRadius:7, padding:'5px 9px', cursor:'pointer', fontSize:13 }}>🗑️</button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}