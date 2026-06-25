import { T } from '../../utils/constants'

export function Modal({ open, onClose, title, children }) {
  if (!open) return null
  return (
    <div onClick={onClose} style={{
      position:'fixed', inset:0, background:'rgba(15,17,23,0.55)',
      display:'flex', alignItems:'center', justifyContent:'center',
      zIndex:1000, padding:16,
    }}>
      <div onClick={e => e.stopPropagation()} style={{
        background:T.surface, borderRadius:20, padding:28,
        width:'100%', maxWidth:460, boxShadow:'0 20px 60px rgba(0,0,0,0.2)',
        maxHeight:'90vh', overflowY:'auto',
      }}>
        <div style={{ display:'flex', justifyContent:'space-between', alignItems:'center', marginBottom:20 }}>
          <h3 style={{ margin:0, fontSize:18, fontWeight:700 }}>{title}</h3>
          <button onClick={onClose} style={{ background:'none', border:'none', fontSize:20, cursor:'pointer', color:'#8A94A6' }}>✕</button>
        </div>
        {children}
      </div>
    </div>
  )
}