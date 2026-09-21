import { NavLink } from 'react-router-dom'
import Logo from './Logo'
import Icon from './Icon'
import { useAuth } from '../context/AuthContext'

const links = [
  { to: '/dashboard', label: 'Dashboard', icon: 'home' },
  { to: '/diet-plan', label: 'My Plan', icon: 'calendar' },
  { to: '/food', label: 'Nutrition', icon: 'apple' },
  { to: '/workout-plan', label: 'Workouts', icon: 'dumbbell' },
  { to: '/progress', label: 'Trackers', icon: 'chart' },
  { to: '/ai-chat', label: 'AI Assistant', icon: 'bot' },
  { to: '/period-wellness', label: 'Period Wellness', icon: 'drop' },
  { to: '/pregnancy-guide', label: 'Pregnancy Guide', icon: 'heart' },
  { to: '/profile', label: 'Profile', icon: 'user' },
  { to: '/settings', label: 'Settings', icon: 'settings' },
]

export default function Sidebar() {
  const { logout } = useAuth()
  return (
    <aside className="sidebar">
      <div className="sidebar-brand"><Logo size={38} /></div>
      <nav className="nav-list">
        {links.map((link) => (
          <NavLink key={link.to} to={link.to} className={({ isActive }) => `nav-item${isActive ? ' active' : ''}`}>
            <Icon name={link.icon} size={20} />
            <span>{link.label}</span>
          </NavLink>
        ))}
      </nav>
      <div className="sidebar-bottom">
        <button className="logout-btn" onClick={logout}><Icon name="logout" size={21} /><span>Logout</span></button>
        <div className="changes-card">
          <div className="leaf-deco leaf-one" />
          <div className="leaf-deco leaf-two" />
          <span>Small Steps.</span>
          <strong>Big Changes</strong>
          <Icon name="arrow" size={17} />
        </div>
      </div>
    </aside>
  )
}
