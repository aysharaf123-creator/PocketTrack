import { createContext, useContext, useState } from 'react'
import { login as apiLogin, register as apiRegister } from '../api/authApi'

const AuthCtx = createContext(null)
export const useAuth = () => useContext(AuthCtx)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem('pt_user')) } catch { return null }
  })

  const login = async (email, password) => {
    const res = await apiLogin({ email, password })
    localStorage.setItem('pt_token', res.token)
    const u = { id: res.userId, name: res.name, email: res.email }
    localStorage.setItem('pt_user', JSON.stringify(u))
    setUser(u)
  }

  const register = async (name, email, password) => {
    const res = await apiRegister({ name, email, password })
    localStorage.setItem('pt_token', res.token)
    const u = { id: res.userId, name: res.name, email: res.email }
    localStorage.setItem('pt_user', JSON.stringify(u))
    setUser(u)
  }

  const logout = () => {
    localStorage.removeItem('pt_token')
    localStorage.removeItem('pt_user')
    setUser(null)
  }

  return <AuthCtx.Provider value={{ user, login, register, logout }}>{children}</AuthCtx.Provider>
}