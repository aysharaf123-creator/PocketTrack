import { NavLink } from 'react-router-dom'
import { T } from '../utils/constants'

const NAV = [
  { to:'/',         label:'Dashboard', icon:'📊' },
  { to:'/expenses', label:'Expenses',  icon:'💸' },
  { to:'/income',   label:'Income',    icon:'💵' },
  { to:'/profile',  label:'Profile',   icon:'👤' },
]

export function MobileNav() {
  return (
    <nav style={{
      position:'fixed', bottom:0, left:0, right:0,
      background:T.surface, borderTop:`1px solid ${T.border}`,
      display:'flex', padding:'6px 0 max(6px, env(safe-area-inset-bottom))',
      zIndex:200,
    }}>
      {NAV.map(n => (
        <NavLink key={n.to} to={n.to} end={n.to==='/'} style={({ isActive }) => ({
          flex:1, display:'flex', flexDirection:'column', alignItems:'center', gap:3,
          textDecoration:'none', padding:'4px 0',
        })}>
          {({ isActive }) => (
            <>
              <span style={{ fontSize:21 }}>{n.icon}</span>
              <span style={{ fontSize:10, fontWeight: isActive ? 700 : 500, color: isActive ? T.accent : T.muted }}>
                {n.label}
              </span>
            </>
          )}
        </NavLink>
      ))}
    </nav>
  )
}