import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  UserCircle,
  Save,
  ShieldCheck,
  AlertCircle
} from 'lucide-react'

import toast from 'react-hot-toast'

import { useAuth } from '../../context/AuthContext'
import { customerApi } from '../../api/customerApi'

export default function ProfilePage() {

  const { user } = useAuth()
  const navigate = useNavigate()

  const [profile, setProfile] = useState(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [loadError, setLoadError] = useState(false)

  const [form, setForm] = useState({
    fullName: user?.fullName || '',
    phone: '',
    address: '',
    dateOfBirth: ''
  })

  useEffect(() => {
    let active = true

    async function loadProfile() {
      try {
        const { data } = await customerApi.getProfile()

        if (!active) return

        setProfile(data)

        setForm({
          fullName: data.fullName || '',
          phone: data.phone || '',
          address: data.address || '',
          dateOfBirth: data.dateOfBirth || ''
        })

      } catch (error) {
        if (!active) return

        if (error.response?.status !== 404) {
          setLoadError(true)
          toast.error('Unable to load customer profile')
        }
      } finally {
        if (active) setLoading(false)
      }
    }

    loadProfile()

    return () => {
      active = false
    }
  }, [])

  function handleChange(event) {
    const { name, value } = event.target

    setForm(previous => ({
      ...previous,
      [name]: value
    }))
  }

  async function handleSubmit(event) {
    event.preventDefault()

    if (!/^[0-9]{10,15}$/.test(form.phone)) {
      toast.error('Enter a valid phone number')
      return
    }

    if (!form.fullName.trim() || !form.address.trim()) {
      toast.error('Complete all required fields')
      return
    }

    const today = new Date()

    if (!form.dateOfBirth ||
        new Date(form.dateOfBirth) >= today) {
      toast.error('Enter a valid date of birth')
      return
    }

    setSaving(true)

    try {
      const payload = {
        fullName: form.fullName.trim(),
        phone: form.phone,
        address: form.address.trim(),
        dateOfBirth: form.dateOfBirth
      }

      const response = profile
        ? await customerApi.updateProfile(payload)
        : await customerApi.createProfile(payload)

      setProfile(response.data)

      toast.success(
        profile
          ? 'Profile updated successfully'
          : 'Customer profile created successfully'
      )

      if (!profile) {
        navigate('/customer/dashboard', { replace: true })
      }

    } catch (error) {
      toast.error(
        error.response?.data?.message ||
        'Unable to save customer profile'
      )
    } finally {
      setSaving(false)
    }
  }

  if (loading) {
    return <div className="panel">Loading profile...</div>
  }

  if (loadError) {
    return (
      <div className="panel">
        <h2>Unable to load profile</h2>
        <p>Please check the backend connection and try again.</p>
        <button
          className="secondary-button"
          onClick={() => window.location.reload()}
        >
          Retry
        </button>
      </div>
    )
  }

  return (
    <section>

      <div className="page-heading">
        <h1>{profile ? 'My Profile' : 'Complete Your Profile'}</h1>
        <p>Manage your personal banking information.</p>
      </div>

      {!profile && (
        <div className="info-banner">
          <AlertCircle size={21} />
          Complete your customer profile before using banking services.
        </div>
      )}

      <div className="panel profile-panel">

        <div className="profile-heading">
          <div className="profile-avatar">
            <UserCircle size={48} />
          </div>

          <div>
            <h2>{form.fullName || 'New Customer'}</h2>
            <p>{user?.email}</p>

            {profile && (
              <span className="status-label">
                <ShieldCheck size={15} />
                {profile.status}
              </span>
            )}
          </div>
        </div>

        <form onSubmit={handleSubmit}>

          <div className="form-grid">

            <div className="field">
              <label htmlFor="fullName">Full name</label>
              <input
                id="fullName"
                name="fullName"
                value={form.fullName}
                onChange={handleChange}
                maxLength={100}
                required
              />
            </div>

            <div className="field">
              <label htmlFor="email">Email address</label>
              <input
                id="email"
                value={user?.email || ''}
                readOnly
              />
            </div>

            <div className="field">
              <label htmlFor="phone">Phone number</label>
              <input
                id="phone"
                name="phone"
                type="tel"
                value={form.phone}
                onChange={handleChange}
                pattern="[0-9]{10,15}"
                placeholder="Enter phone number"
                required
              />
            </div>

            <div className="field">
              <label htmlFor="dateOfBirth">Date of birth</label>
              <input
                id="dateOfBirth"
                name="dateOfBirth"
                type="date"
                value={form.dateOfBirth}
                onChange={handleChange}
                required
              />
            </div>

            <div className="field full-width">
              <label htmlFor="address">Address</label>
              <textarea
                id="address"
                name="address"
                rows={4}
                value={form.address}
                onChange={handleChange}
                maxLength={500}
                placeholder="Enter your address"
                required
              />
            </div>

          </div>

          <button
            className="primary-button save-button"
            disabled={saving}
          >
            <Save size={18} />
            {saving
              ? 'Saving...'
              : profile
                ? 'Save Changes'
                : 'Complete Profile'}
          </button>

        </form>
      </div>
    </section>
  )
}
