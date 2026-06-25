import { useEffect } from 'react'
import { T } from '../../utils/constants'

export function Toast({ msg, type='success', onClose }) {
  useEffect(() => {
    const t = setTimeout(onClose, 3500)
    return () => clearTimeout(t)
  }, [onClose])

  return (
    <div style={{
      position:'fixed', bottom:24, right:24, zIndex:2000,
      background: type==='error' ? T.expense : T.income,
      color:'#fff', padding:'12px 20px', borderRadius:12,
      fontSize:14, fontWeight:600, boxShadow:'0 8px 24px rgba(0,0,0,0.18)',
      display:'flex', alignItems:'center', gap:10, maxWidth:320,
    }}>
      <span>{type==='error' ? '⚠️' : '✓'}</span>
      <span style={{ flex:1 }}>{msg}</span>
      <button onClick={onClose} style={{ background:'none', border:'none', color:'inherit', cursor:'pointer', opacity:0.8 }}>✕</button>
    </div>
  )
}