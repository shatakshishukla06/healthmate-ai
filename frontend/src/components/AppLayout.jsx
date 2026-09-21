import { Outlet, useLocation, Link, useNavigate } from 'react-router-dom'
import { useEffect, useRef, useState } from 'react'
import Sidebar from './Sidebar'
import ThemeToggle from './ThemeToggle'
import Icon from './Icon'
import { useAuth } from '../context/AuthContext'

const titles = {
  '/dashboard': 'Dashboard', '/food': 'Nutrition', '/diet-plan': 'My Plan', '/workout-plan': 'Workouts',
  '/progress': 'Trackers', '/ai-chat': 'AI Assistant', '/profile': 'Profile', '/settings': 'Settings',
  '/period-wellness': 'Period Wellness', '/pregnancy-guide': 'Pregnancy Guide',
}

export default function AppLayout() {
  const location = useLocation()
  const navigate = useNavigate()
  const { user, logout } = useAuth()
  const [profileOpen, setProfileOpen] = useState(false)
  const [search, setSearch] = useState('')
  const menuRef = useRef(null)
  const initial = user?.fullName?.charAt(0)?.toUpperCase() || 'U'
  const name = user?.fullName || 'Your account'

  useEffect(() => {
    function closeMenu(e) {
      if (menuRef.current && !menuRef.current.contains(e.target)) setProfileOpen(false)
    }
    document.addEventListener('mousedown', closeMenu)
    return () => document.removeEventListener('mousedown', closeMenu)
  }, [])

  function submitSearch(e) {
    e.preventDefault()
    const q = search.trim()
    if (!q) return
    navigate(`/food?query=${encodeURIComponent(q)}`)
  }

  function handleLogout() {
    setProfileOpen(false)
    logout()
    navigate('/login')
  }

  return (
    <div className="app-shell">
      <Sidebar />
      <div className="mobile-topbar">
        <LogoMini />
        <div className="mobile-top-actions"><ThemeToggle /></div>
      </div>
      <main className="main-area">
        <header className="dashboard-topbar">
          <form className="search-box" onSubmit={submitSearch}>
            <Icon name="search" size={19} />
            <input aria-label="Search foods" value={search} onChange={e => setSearch(e.target.value)} placeholder="Search for food, or press Enter..." />
          </form>
          <div className="topbar-right">
            <ThemeToggle />
            <div className="profile-menu-wrap" ref={menuRef}>
              <button className="profile-mini profile-mini-button" onClick={() => setProfileOpen(v => !v)} aria-expanded={profileOpen} aria-label="Open account menu">
                <div className="avatar">{initial}</div>
                <div><strong>{name}</strong><span>{user?.email || ''}</span></div>
                <span className={`chevron ${profileOpen ? 'open' : ''}`}>⌄</span>
              </button>
              {profileOpen && (
                <div className="profile-dropdown">
                  <div className="profile-dropdown-head">
                    <strong>{name}</strong>
                    <span>{user?.email || ''}</span>
                  </div>
                  <Link to="/profile" onClick={() => setProfileOpen(false)}><Icon name="user" size={16}/> Profile</Link>
                  <Link to="/settings" onClick={() => setProfileOpen(false)}><Icon name="settings" size={16}/> Settings</Link>
                  <button onClick={handleLogout}><Icon name="logout" size={16}/> Log out</button>
                </div>
              )}
            </div>
          </div>
        </header>
        {location.pathname !== '/dashboard' && <div className="mobile-page-title">{titles[location.pathname] || 'HealthMate AI'}</div>}
        <Outlet />
      </main>
      <nav className="mobile-bottom-nav">
        <Link to="/dashboard"><Icon name="home" size={20}/><span>Home</span></Link>
        <Link to="/food"><Icon name="apple" size={20}/><span>Track</span></Link>
        <Link to="/ai-chat"><Icon name="bot" size={20}/><span>AI</span></Link>
        <Link to="/profile"><Icon name="user" size={20}/><span>Profile</span></Link>
      </nav>
    </div>
  )
}

function LogoMini() { return <Link to="/dashboard" className="mobile-logo"><span className="logo-mark-mini">✦</span><span>HealthMate <b>AI</b></span></Link> }
