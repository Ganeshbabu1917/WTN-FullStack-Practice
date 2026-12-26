import { useState } from 'react'
import { Link, useNavigate, Navigate } from 'react-router-dom'
import {
  Landmark,
  User,
  Mail,
  LockKeyhole,
  Eye,
  EyeOff
} from 'lucide-react'

import toast from 'react-hot-toast'
import { useAuth } from '../../context/AuthContext'

export default function RegisterPage() {

  const { user, register } = useAuth()
  const navigate = useNavigate()

  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    confirmPassword: ''
  })

  const [showPassword, setShowPassword] = useState(false)
  const [loading, setLoading] = useState(false)

  function handleChange(event) {
    const { name, value } = event.target

    setForm(previous => ({
      ...previous,
      [name]: value
    }))
  }

  async function handleSubmit(event) {
    event.preventDefault()

    if (!form.fullName.trim()) {
      toast.error('Enter your full name')
      return
    }

    if (form.password.length < 8) {
      toast.error('Password must contain at least 8 characters')
      return
    }

    if (form.password !== form.confirmPassword) {
      toast.error('Passwords do not match')
      return
    }

    setLoading(true)

    try {
      await register({
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        password: form.password
      })

      toast.success('Registration successful. Please sign in.')

      navigate('/login', { replace: true })

    } catch (error) {
      toast.error(
        error.response?.data?.message ||
        'Registration failed. Please try again.'
      )
    } finally {
      setLoading(false)
    }
  }

  if (user) {
    return <Navigate to={
      user.role === 'ADMIN'
        ? '/admin/dashboard'
        : '/customer/dashboard'
    } replace />
  }

  return (
    <div className="auth-screen">

      <section className="auth-branding">
        <Landmark size={55} />
        <h1>Start your banking journey</h1>
        <p>
          Create your account and manage your finances,
          transfers and transactions in one place.
        </p>
        <span>Educational Banking Simulation</span>
      </section>

      <section className="auth-form-section">

        <form className="auth-form" onSubmit={handleSubmit}>

          <div className="login-logo">
            <Landmark size={30} />
          </div>

          <h1>Create account</h1>
          <p>Register as a new banking customer.</p>

          <label htmlFor="fullName">Full name</label>

          <div className="input-group">
            <User size={19} />
            <input
              id="fullName"
              name="fullName"
              value={form.fullName}
              onChange={handleChange}
              placeholder="Enter your full name"
              autoComplete="name"
              maxLength={100}
              required
            />
          </div>

          <label htmlFor="email">Email address</label>

          <div className="input-group">
            <Mail size={19} />
            <input
              id="email"
              name="email"
              type="email"
              value={form.email}
              onChange={handleChange}
              placeholder="Enter your email"
              autoComplete="email"
              maxLength={150}
              required
            />
          </div>

          <label htmlFor="password">Password</label>

          <div className="input-group">
            <LockKeyhole size={19} />
            <input
              id="password"
              name="password"
              type={showPassword ? 'text' : 'password'}
              value={form.password}
              onChange={handleChange}
              placeholder="Create a password"
              autoComplete="new-password"
              minLength={8}
              required
            />

            <button
              type="button"
              className="password-toggle"
              aria-label={showPassword ? 'Hide password' : 'Show password'}
              onClick={() => setShowPassword(!showPassword)}
            >
              {showPassword
                ? <EyeOff size={19} />
                : <Eye size={19} />}
            </button>
          </div>

          <label htmlFor="confirmPassword">Confirm password</label>

          <div className="input-group">
            <LockKeyhole size={19} />
            <input
              id="confirmPassword"
              name="confirmPassword"
              type={showPassword ? 'text' : 'password'}
              value={form.confirmPassword}
              onChange={handleChange}
              placeholder="Confirm your password"
              autoComplete="new-password"
              required
            />
          </div>

          <button
            className="primary-button"
            disabled={loading}
          >
            {loading ? 'Creating account...' : 'Create Account'}
          </button>

          <div className="auth-link">
            Already registered? <Link to="/login">Sign In</Link>
          </div>

          <small className="simulation-note">
            This application uses simulated money only.
          </small>

        </form>
      </section>
    </div>
  )
}
