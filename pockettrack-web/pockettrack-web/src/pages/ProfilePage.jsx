import { useAuth } from '../context/AuthContext'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { T } from '../utils/constants'

export function ProfilePage() {
  const { user, logout } = useAuth()

  return (
    <div>
      <div style={{ marginBottom:24 }}>
        <h2 style={{ margin:0, fontSize:22, fontWeight:800, color:T.ink }}>Profile</h2>
        <p style={{ margin:'4px 0 0', fontSize:13, color:T.muted }}>Manage your account</p>
      </div>

      <Card style={{ maxWidth:460 }}>
        <div style={{ display:'flex', alignItems:'center', gap:16, marginBottom:28 }}>
          <div style={{
            width:60, height:60, borderRadius:'50%', background:T.grad,
            color:'#fff', display:'flex', alignItems:'center', justifyContent:'center',
            fontSize:26, fontWeight:800, flexShrink:0,
          }}>
            {user?.name?.[0]?.toUpperCase()}
          </div>
          <div>
            <div style={{ fontSize:18, fontWeight:700, color:T.ink }}>{user?.name}</div>
            <div style={{ fontSize:13, color:T.muted }}>{user?.email}</div>
          </div>
        </div>

        <div style={{ borderTop:`1px solid ${T.border}`, paddingTop:20 }}>
          {[['Full Name', user?.name], ['Email Address', user?.email]].map(([k, v]) => (
            <div key={k} style={{ display:'flex', justifyContent:'space-between', alignItems:'center', padding:'10px 0', borderBottom:`1px solid ${T.border}` }}>
              <span style={{ color:T.muted, fontSize:13 }}>{k}</span>
              <span style={{ fontWeight:600, fontSize:14, color:T.ink }}>{v}</span>
            </div>
          ))}
          <Button variant="danger" onClick={logout} style={{ width:'100%', marginTop:20 }}>
            Sign Out
          </Button>
        </div>
      </Card>
    </div>
  )
}