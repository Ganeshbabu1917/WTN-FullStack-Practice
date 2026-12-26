import { useEffect, useState } from 'react'
import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { customerApi } from '../api/customerApi'

export default function CustomerProfileGuard() {

  const location = useLocation()
  const [status, setStatus] = useState('loading')

  useEffect(() => {
    let active = true

    setStatus('loading')

    customerApi.getProfile()
      .then(({ data }) => {
        if (active) {
          setStatus(
            data.status === 'ACTIVE'
              ? 'ready'
              : 'inactive'
          )
        }
      })
      .catch(error => {
        if (active) {
          setStatus(
            error.response?.status === 404
              ? 'missing'
              : 'error'
          )
        }
      })

    return () => {
      active = false
    }
  }, [location.pathname])

  if (location.pathname === '/customer/profile') {
    return <Outlet />
  }

  if (status === 'loading') {
    return <div className="panel">Loading customer profile...</div>
  }

  if (status === 'missing') {
    return <Navigate to="/customer/profile" replace />
  }

  if (status === 'inactive') {
    return (
      <div className="panel">
        <h2>Account restricted</h2>
        <p>Your customer profile is not active.</p>
      </div>
    )
  }

  if (status === 'error') {
    return (
      <div className="panel">
        <h2>Service temporarily unavailable</h2>
        <button
          className="secondary-button"
          onClick={() => window.location.reload()}
        >
          Retry
        </button>
      </div>
    )
  }

  return <Outlet />
}
