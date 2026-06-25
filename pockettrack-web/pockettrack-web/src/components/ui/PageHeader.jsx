import { T } from '../../utils/constants'

export function PageHeader({ title, subtitle, action }) {
  return (
    <div style={{ display:'flex', justifyContent:'space-between', alignItems:'flex-start', marginBottom:24, flexWrap:'wrap', gap:12 }}>
      <div>
        <h2 style={{ margin:0, fontSize:22, fontWeight:800, color:T.ink, letterSpacing:-0.3 }}>{title}</h2>
        {subtitle && <p style={{ margin:'4px 0 0', fontSize:13, color:T.muted }}>{subtitle}</p>}
      </div>
      {action}
    </div>
  )
}