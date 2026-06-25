import { T } from '../../utils/constants'

export function Select({ label, options=[], placeholder='Select...', ...props }) {
  return (
    <div style={{ marginBottom:16 }}>
      {label && <label style={{ display:'block', fontSize:13, fontWeight:600, color:T.ink, marginBottom:6 }}>{label}</label>}
      <select {...props} style={{
        width:'100%', padding:'10px 14px', borderRadius:10, fontSize:14,
        border:`1.5px solid ${T.border}`, outline:'none',
        background:T.paper, color:T.ink, cursor:'pointer',
      }}>
        <option value="">{placeholder}</option>
        {options.map(o => <option key={o} value={o}>{o}</option>)}
      </select>
    </div>
  )
}