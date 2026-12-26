import { Link } from 'react-router-dom'
import { Bell, Menu, ShieldCheck } from 'lucide-react'
import { useAuth } from '../../context/AuthContext'

export default function Header({ onMenuClick }) {
  const { user } = useAuth()

  const prefix = user?.role === 'ADMIN'
    ? '/admin'
    : '/customer'

  const initials = user?.fullName
    ?.split(' ')
    .map(name => name[0])
    .slice(0, 2)
    .join('')
    .toUpperCase() || 'U'

  return (
    <header className="header">
      <div className="header-left">

        <button
          className="menu-button"
          onClick={onMenuClick}
          aria-label="Open menu"
        >
          <Menu size={23} />
        </button>

        <div>
          <h3>Banking & Financial Management</h3>
          <small>Welcome to your banking portal</small>
        </div>
      </div>

      <div className="header-right">
        <div className="secure-label">
          <ShieldCheck size={17} />
          Authenticated
        </div>

        <Link
          to={`${prefix}/notifications`}
          className="icon-button"
          aria-label="Notifications"
        >
          <Bell size={21} />
        </Link>

        <div className="user-info">
          <div className="avatar">{initials}</div>
          <div className="user-details">
            <strong>{user?.fullName}</strong>
            <small>{user?.role}</small>
          </div>
        </div>
      </div>
    </header>
  )
}
