import { Link, useNavigate } from 'react-router-dom'
import { useAuthStore } from '../../store/authStore'
import { useThemeStore } from '../../store/themeStore'
import { LogOut, LayoutDashboard, Sun, Moon } from 'lucide-react'

export default function Navbar() {
  const { user, logout } = useAuthStore()
  const { dark, toggle } = useThemeStore()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <nav className="border-b border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 px-6 py-3 flex items-center justify-between">
      <Link to="/projects" className="flex items-center gap-2 font-semibold text-gray-900 dark:text-white">
        <LayoutDashboard size={20} className="text-indigo-600 dark:text-indigo-400" />
        TaskFlow
      </Link>
      <div className="flex items-center gap-4">
        <span className="text-sm text-gray-600 dark:text-gray-300">{user?.name}</span>
        <button
          onClick={toggle}
          className="text-gray-500 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white transition-colors"
          aria-label="Toggle dark mode"
        >
          {dark ? <Sun size={18} /> : <Moon size={18} />}
        </button>
        <button
          onClick={handleLogout}
          className="flex items-center gap-1 text-sm text-gray-500 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white transition-colors"
        >
          <LogOut size={16} />
          Logout
        </button>
      </div>
    </nav>
  )
}
