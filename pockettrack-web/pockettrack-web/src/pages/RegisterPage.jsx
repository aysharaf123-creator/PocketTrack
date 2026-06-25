import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { Input } from '../components/ui/Input'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { Toast } from '../components/ui/Toast'
import { T } from '../utils/constants'

export function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ name:'', email:'', password:'' })
  const [errors, setErrors] = useState({})
  const [loading, setLoading] = useState(false)
  const [toast, setToast] = useState(null)

  const set = (k) => (e) => setForm(f => ({ ...f, [k]: e.target.value }))

  const validate = () => {
    const e = {}
    if (!form.name.trim()) e.name = 'Name is required'
    if (!form.email.includes('@')) e.email = 'Enter a valid email'
    if (form.password.length < 6) e.password = 'Minimum 6 characters'
    setErrors(e)
    return !Object.keys(e).length
  }

  const submit = async () => {
    if (!validate()) return
    setLoading(true)
    try {
      await register(form.name, form.email, form.password)
      navigate('/')
    } catch (err) {
      setToast({ msg: String(err), type:'error' })
    } finally {
      setLoading(false)
    }
  }

  return (
    <div style={{
      minHeight:'100vh', background:`linear-gradient(160deg, ${T.accentL} 0%, ${T.paper} 60%)`,
      display:'flex', alignItems:'center', justifyContent:'center', padding:16,
    }}>
      <div style={{ width:'100%', maxWidth:400 }}>
        <div style={{ textAlign:'center', marginBottom:36 }}>
          <div style={{ width:62, height:62, borderRadius:18, background:T.grad, display:'inline-flex', alignItems:'center', justifyContent:'center', fontSize:30, marginBottom:14 }}>💰</div>
          <h1 style={{ margin:0, fontSize:28, fontWeight:800, color:T.ink, letterSpacing:-0.5 }}>PocketTrack</h1>
          <p style={{ margin:'8px 0 0', color:T.muted, fontSize:14 }}>Start tracking in seconds.</p>
        </div>

        <Card>
          <h2 style={{ margin:'0 0 20px', fontSize:18, fontWeight:700 }}>Create Account</h2>
          <Input label="Full Name"  value={form.name}     onChange={set('name')}     placeholder="John Doe"           error={errors.name}/>
          <Input label="Email"      type="email" value={form.email}    onChange={set('email')}    placeholder="you@example.com"    error={errors.email}/>
          <Input label="Password"   type="password" value={form.password} onChange={set('password')} placeholder="Min. 6 characters"  error={errors.password}/>
          <Button style={{ width:'100%', marginTop:4 }} loading={loading} onClick={submit}>Create Account</Button>
        </Card>

        <p style={{ textAlign:'center', marginTop:16, fontSize:13, color:T.muted }}>
          Already have an account?{' '}
          <Link to="/login" style={{ color:T.accent, fontWeight:600 }}>Sign in</Link>
        </p>
      </div>
      {toast && <Toast {...toast} onClose={() => setToast(null)}/>}
    </div>
  )
}