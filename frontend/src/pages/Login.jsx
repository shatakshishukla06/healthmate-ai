import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { getErrorMessage } from '../lib/api'
import Logo from '../components/Logo'
import Icon from '../components/Icon'
import ThemeToggle from '../components/ThemeToggle'

export default function Login() {
  const { login } = useAuth(); const navigate = useNavigate()
  const [email, setEmail] = useState(''); const [password, setPassword] = useState(''); const [showPassword, setShowPassword] = useState(false)
  const [error, setError] = useState(''); const [loading, setLoading] = useState(false)
  async function handleSubmit(e) { e.preventDefault(); setError(''); setLoading(true); try { await login(email, password); navigate('/dashboard') } catch (err) { setError(getErrorMessage(err, 'Invalid email or password.')) } finally { setLoading(false) } }
  return <AuthShell mode="login">
    <div className="auth-brand"><Logo size={38} /></div>
    <h1>Welcome Back</h1><p className="auth-sub">Glad to see you again!<br/>Continue your wellness journey.</p>
    {error && <div className="error-banner">{error}</div>}
    <form onSubmit={handleSubmit}>
      <div className="field"><label>Email</label><input type="email" required value={email} onChange={e=>setEmail(e.target.value)} placeholder="Enter your email" /></div>
      <div className="field"><label>Password</label><div className="password-field"><input type={showPassword ? 'text' : 'password'} required value={password} onChange={e=>setPassword(e.target.value)} placeholder="Enter your password"/><button type="button" className="password-toggle" onClick={()=>setShowPassword(v=>!v)} aria-label={showPassword ? 'Hide password' : 'Show password'}><Icon name="eye" size={17}/></button></div></div>
      <button className="btn btn-primary btn-block auth-submit" disabled={loading}>{loading ? 'Logging in...' : 'Log in'}</button>
    </form>
    <p className="auth-switch">Don't have an account? <Link to="/register">Sign up</Link></p>
  </AuthShell>
}

export function AuthShell({ children }) {
  return <div className="auth-page"><div className="auth-theme"><ThemeToggle/></div><section className="auth-visual"><div className="auth-nav"><Logo size={38}/><div className="auth-nav-actions"><ThemeToggle/><Link to="/login" className="nav-login">Login</Link><Link to="/register" className="nav-start">Get Started</Link></div></div><div className="hero-copy"><span className="eyebrow"><Icon name="sparkle" size={14}/> Your AI-Powered Wellness Companion</span><h2>A Healthier,<br/>Happier <em>You</em></h2><p>Personalized nutrition, fitness, and wellness guidance — powered by AI, designed around your body, your goals, and your life.</p><div className="hero-actions"><Link to="/register" className="btn btn-primary">Get Started <Icon name="arrow" size={17}/></Link></div></div><div className="hero-art"><img src="/hero-art-reference.png" alt="HealthMate AI wellness illustration"/></div><div className="hero-stats"><div><b>Personalized</b><span>Wellness guidance</span></div><div><b>AI-powered</b><span>Health companion</span></div><div><b>24/7</b><span>Available support</span></div></div></section><section className="auth-panel"><div className="auth-card">{children}</div><div className="auth-side-quote"><span>“</span> A healthier you,<br/> one day at a time. <b>♥</b></div></section></div>
}
