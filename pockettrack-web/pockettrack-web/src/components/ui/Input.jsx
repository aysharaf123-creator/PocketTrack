import { useState } from 'react'
import { T } from '../../utils/constants'

export function Input({ label, error, style={}, ...props }) {
  const [focused, setFocused] = useState(false)
  return (
    <div style={{ marginBottom:16 }}>
      {label && <label style={{ display:'block', fontSize:13, fontWeight:600, color:T.ink, marginBottom:6 }}>{label}</label>}
      <input
        {...props}
        style={{
          width:'100%', padding:'10px 14px', borderRadius:10, fontSize:14,
          outline:'none', background:T.paper, color:T.ink,
          border:`1.5px solid ${error ? T.expense : focused ? T.accent : T.border}`,
          transition:'border-color 0.2s', ...style,
        }}
        onFocus={() => setFocused(true)}
        onBlur={() => setFocused(false)}
      />
      {error && <p style={{ margin:'4px 0 0', fontSize:12, color:T.expense }}>{error}</p>}
    </div>
  )
}