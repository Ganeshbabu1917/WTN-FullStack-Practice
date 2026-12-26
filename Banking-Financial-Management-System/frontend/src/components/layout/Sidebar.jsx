import { NavLink } from 'react-router-dom'
import { Landmark, LogOut, X } from 'lucide-react'

import { useAuth } from '../../context/AuthContext'

import {
  customerNavigation,
  adminNavigation
} from '../../utils/navigation'

export default function Sidebar({ open, onClose }) {
  const { user, logout } = useAuth()

  const isAdmin = user?.role === 'ADMIN'
  const prefix = isAdmin ? '/admin' : '/customer'

  const navigation = isAdmin
    ? adminNavigation
    : customerNavigation

  return (
    <aside className={`sidebar ${open ? 'sidebar-open' : ''}`}>

      <div className="brand">
        <div className="brand-icon">
          <Landmark size={25} />
        </div>

        <div>
          <strong>Banking</strong>
          <small>Financial Management</small>
        </div>

        <button
          className="mobile-close"
          onClick={onClose}
          aria-label="Close menu"
        >
          <X size={20} />
        </button>
      </div>

      <div className="portal-label">
        {isAdmin ? 'ADMIN PORTAL' : 'CUSTOMER PORTAL'}
      </div>

      <nav className="navigation">
        {navigation.map(item => {
          const Icon = item.icon

          return (
            <NavLink
              key={item.path}
              to={`${prefix}/${item.path}`}
              onClick={onClose}
              className={({ isActive }) =>
                `nav-item ${isActive ? 'active' : ''}`
              }
            >
              <Icon size={19} />
              <span>{item.label}</span>
            </NavLink>
          )
        })}
      </nav>

      <div className="sidebar-footer">
        <button className="logout-button" onClick={logout}>
          <LogOut size={19} />
          Sign Out
        </button>

        <small>Simulated Banking System</small>
      </div>
    </aside>
  )
}
