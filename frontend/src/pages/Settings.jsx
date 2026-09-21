import { Link } from 'react-router-dom'
import Icon from '../components/Icon'
import { useAuth } from '../context/AuthContext'
import { useTheme } from '../context/ThemeContext'

// Replaces the old static placeholder - every control here is real and functional.
export default function Settings() {
  const { user, logout } = useAuth()
  const { theme, toggleTheme } = useTheme()

  return (
    <div className="feature-page">
      <div className="feature-hero" style={{ background: 'linear-gradient(130deg,#4b3b86,#8e6bc7)' }}>
        <div className="feature-icon"><Icon name="settings" size={28} /></div>
        <div>
          <span>HEALTHMATE AI</span>
          <h1>Settings</h1>
          <p>Manage your account and appearance preferences.</p>
        </div>
      </div>

      <div className="grid" style={{ marginTop: 16 }}>
        <div className="card span-6">
          <div className="card-label">APPEARANCE</div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <div>
              <div style={{ fontWeight: 700, fontSize: 14 }}>Theme</div>
              <div style={{ fontSize: 12, color: 'var(--text-muted)' }}>Currently: {theme === 'dark' ? 'Dark mode' : 'Light mode'}</div>
            </div>
            <button className="btn btn-primary" onClick={toggleTheme}>
              <Icon name={theme === 'dark' ? 'sun' : 'moon'} size={16} />
              Switch to {theme === 'dark' ? 'light' : 'dark'}
            </button>
          </div>
        </div>

        <div className="card span-6">
          <div className="card-label">ACCOUNT</div>
          <p style={{ fontSize: 13.5, marginBottom: 4 }}><strong>{user?.fullName}</strong></p>
          <p style={{ fontSize: 12.5, color: 'var(--text-muted)', marginBottom: 14 }}>{user?.email}</p>
          <Link to="/profile" className="btn btn-ghost" style={{ marginRight: 10 }}>Edit profile</Link>
          <button className="btn btn-ghost" onClick={logout} style={{ color: '#ef6fae' }}>Log out</button>
        </div>
      </div>

      <div className="medical-note" style={{ marginTop: 20 }}>
        HealthMate AI provides general wellness information and is not a substitute for professional medical advice.
      </div>
    </div>
  )
}
