import { createContext, useContext, useState } from 'react'
import api from '../lib/api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('hm_user')
    return saved ? JSON.parse(saved) : null
  })

  function saveSession(data) {
    localStorage.setItem('hm_token', data.token)
    localStorage.setItem('hm_user', JSON.stringify({ fullName: data.fullName, email: data.email }))
    setUser({ fullName: data.fullName, email: data.email })
  }

  async function login(email, password) {
    const res = await api.post('/auth/login', { email, password })
    saveSession(res.data)
  }

  async function register(fullName, email, password) {
    const res = await api.post('/auth/register', { fullName, email, password })
    saveSession(res.data)
  }

  function logout() {
    localStorage.removeItem('hm_token')
    localStorage.removeItem('hm_user')
    setUser(null)
  }

  const isAuthenticated = !!localStorage.getItem('hm_token')

  return (
    <AuthContext.Provider value={{ user, isAuthenticated, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  return useContext(AuthContext)
}
