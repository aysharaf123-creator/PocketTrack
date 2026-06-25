import { T } from '../../utils/constants'
import { formatCurrency } from '../../utils/formatters'
import { Card } from './Card'

export function StatCard({ label, value, color, icon }) {
  return (
    <Card style={{ flex:1, minWidth:150 }}>
      <div style={{ display:'flex', alignItems:'center', gap:10, marginBottom:12 }}>
        <div style={{ width:38, height:38, borderRadius:10, background:color+'18', display:'flex', alignItems:'center', justifyContent:'center', fontSize:20 }}>
          {icon}
        </div>
        <span style={{ fontSize:11, color:T.muted, fontWeight:700, letterSpacing:0.5, textTransform:'uppercase' }}>{label}</span>
      </div>
      <div style={{ fontSize:24, fontWeight:800, color, letterSpacing:-0.5 }}>{formatCurrency(value)}</div>
    </Card>
  )
}