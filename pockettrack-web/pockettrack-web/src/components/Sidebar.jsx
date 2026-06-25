import { NavLink } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { T } from '../utils/constants'

const NAV = [
  { to:'/',          label:'Dashboard', icon:'📊' },
  { to:'/expenses',  label:'Expenses',  icon:'💸' },
  { to:'/income',    label:'Income',    icon:'💵' },
  { to:'/profile',   label:'Profile',   icon:'👤' },
]

export function Sidebar() {
  const { user } = useAuth()
  return (
    <aside style={{
      width:224, background:T.surface, borderRight:`1px solid ${T.border}`,
      display:'flex', flexDirection:'column',
      position:'fixed', top:0, left:0, bottom:0, zIndex:100,
    }}>
      {/* Brand */}
      <div style={{ padding:'22px 20px 20px', borderBottom:`1px solid ${T.border}` }}>
        <div style={{ display:'flex', alignItems:'center', gap:10 }}>
          <div style={{ width:38, height:38, borderRadius:11, background:T.grad, display:'flex', alignItems:'center', justifyContent:'center', fontSize:20 }}>💰</div>
          <span style={{ fontWeight:800, fontSize:16, letterSpacing:-0.3, color:T.ink }}>PocketTrack</span>
        </div>
      </div>

      {/* Nav */}
      <nav style={{ flex:1, padding:'12px' }}>
        {NAV.map(n => (
          <NavLink key={n.to} to={n.to} end={n.to==='/'} style={({ isActive }) => ({
            display:'flex', alignItems:'center', gap:10,
            padding:'11px 12px', borderRadius:10, marginBottom:2,
            textDecoration:'none', transition:'all 0.15s',
            background: isActive ? T.accentL : 'transparent',
            color: isActive ? T.accent : T.muted,
            fontWeight: isActive ? 700 : 500, fontSize:14,
          })}>
            <span style={{ fontSize:17 }}>{n.icon}</span>
            {n.label}
          </NavLink>
        ))}
      </nav>

      {/* User */}
      <div style={{ padding:'16px 20px', borderTop:`1px solid ${T.border}` }}>
        <div style={{ display:'flex', alignItems:'center', gap:10 }}>
          <div style={{ width:34, height:34, borderRadius:'50%', background:T.grad, color:'#fff', display:'flex', alignItems:'center', justifyContent:'center', fontWeight:800, fontSize:14, flexShrink:0 }}>
            {user?.name?.[0]?.toUpperCase()}
          </div>
          <div style={{ overflow:'hidden' }}>
            <div style={{ fontSize:13, fontWeight:700, color:T.ink, whiteSpace:'nowrap', overflow:'hidden', textOverflow:'ellipsis' }}>{user?.name}</div>
            <div style={{ fontSize:11, color:T.muted, whiteSpace:'nowrap', overflow:'hidden', textOverflow:'ellipsis' }}>{user?.email}</div>
          </div>
        </div>
      </div>
    </aside>
  )
}