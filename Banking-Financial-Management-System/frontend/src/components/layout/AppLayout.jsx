import { useState } from 'react'
import { Outlet } from 'react-router-dom'

import Sidebar from './Sidebar'
import Header from './Header'

export default function AppLayout() {
  const [menuOpen, setMenuOpen] = useState(false)

  return (
    <div className="app-layout">

      {menuOpen && (
        <div
          className="mobile-overlay"
          onClick={() => setMenuOpen(false)}
        />
      )}

      <Sidebar
        open={menuOpen}
        onClose={() => setMenuOpen(false)}
      />

      <div className="main-layout">
        <Header onMenuClick={() => setMenuOpen(true)} />

        <main className="page-content">
          <Outlet />
        </main>

        <footer className="main-footer">
          Banking & Financial Management System |
          Educational Simulation - No Real Money
        </footer>
      </div>
    </div>
  )
}
