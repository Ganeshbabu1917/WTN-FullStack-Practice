import { useState } from 'react'
import { Navigate, useNavigate, Link } from 'react-router-dom'
import { Landmark, Mail, LockKeyhole, Eye, EyeOff } from 'lucide-react'
import toast from 'react-hot-toast'
import { useAuth } from '../../context/AuthContext'

export default function LoginPage() {
  const { user, login } = useAuth()
  const navigate = useNavigate()

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [loading, setLoading] = useState(false)

  if (user) {
    return <Navigate to={
      user.role === 'ADMIN'
        ? '/admin/dashboard'
        : '/customer/dashboard'
    } replace />
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setLoading(true)

    try {
      const profile = await login(email, password)

      toast.success('Login successful')

      navigate(
        profile.role === 'ADMIN'
          ? '/admin/dashboard'
          : '/customer/dashboard',
        { replace: true }
      )
    } catch (error) {
      toast.error(
        error.response?.data?.message ||
        'Login failed. Check your credentials.'
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-screen">

      <section className="auth-branding">
        <Landmark size={55} />
        <h1>Banking & Financial Management</h1>
        <p>Manage your accounts, transfers and finances from one place.</p>
        <span>Educational Banking Simulation</span>
      </section>

      <section className="auth-form-section">
        <form className="auth-form" onSubmit={handleSubmit}>

          <div className="login-logo">
            <Landmark size={30} />
          </div>

          <h1>Welcome back</h1>
          <p>Sign in to your banking account.</p>

          <label htmlFor="email">Email address</label>

          <div className="input-group">
            <Mail size={19} />
            <input
              id="email"
              type="email"
              placeholder="Enter your email"
              value={email}
              onChange={e => setEmail(e.target.value)}
              autoComplete="email"
              required
            />
          </div>

          <label htmlFor="password">Password</label>

          <div className="input-group">
            <LockKeyhole size={19} />
            <input
              id="password"
              type={showPassword ? 'text' : 'password'}
              placeholder="Enter your password"
              value={password}
              onChange={e => setPassword(e.target.value)}
              autoComplete="current-password"
              required
            />
            <button
              type="button"
              className="password-toggle"
              aria-label={showPassword ? 'Hide password' : 'Show password'}
              onClick={() => setShowPassword(!showPassword)}
            >
              {showPassword ? <EyeOff size={19} /> : <Eye size={19} />}
            </button>
          </div>

          <button
            className="primary-button"
            disabled={loading}
          >
            {loading ? 'Signing in...' : 'Sign In'}
          </button>

          <div className="auth-link">
            New customer? <Link to="/register">Create an account</Link>
          </div>

          <small className="simulation-note">
            This application uses simulated money only.
          </small>
        </form>
      </section>
    </div>
  )
}

