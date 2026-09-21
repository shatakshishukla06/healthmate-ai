import { useTheme } from '../context/ThemeContext'
import Icon from './Icon'

export default function ThemeToggle() {
  const { theme, toggleTheme } = useTheme()
  return (
    <button className="theme-switch" onClick={toggleTheme} aria-label="Toggle theme">
      <span className={theme === 'light' ? 'selected' : ''}><Icon name="sun" size={16} /></span>
      <span className={theme === 'dark' ? 'selected' : ''}><Icon name="moon" size={15} /></span>
    </button>
  )
}
