import { T } from '../../utils/constants'
import { Spinner } from './Spinner'

const VARIANTS = {
  primary:   { background: T.grad,  color: '#fff',      border: 'none' },
  secondary: { background: 'transparent', color: T.accent,  border: `1.5px solid ${T.accent}` },
  danger:    { background: 'transparent', color: T.expense, border: `1.5px solid ${T.expense}` },
  ghost:     { background: 'transparent', color: T.muted,   border: 'none' },
  success:   { background: T.income, color: '#fff',      border: 'none' },
}

export function Button({ children, variant='primary', loading, style={}, ...props }) {
  return (
    <button
      {...props}
      disabled={loading || props.disabled}
      style={{
        display:'inline-flex', alignItems:'center', justifyContent:'center', gap:8,
        padding:'10px 20px', borderRadius:10, fontSize:14, fontWeight:600,
        cursor: loading ? 'not-allowed' : 'pointer', transition:'opacity 0.2s',
        opacity: loading ? 0.7 : 1,
        ...VARIANTS[variant], ...style,
      }}
    >
      {loading ? <Spinner size={16}/> : children}
    </button>
  )
}