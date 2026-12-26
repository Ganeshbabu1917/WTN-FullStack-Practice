import { useEffect, useState, useRef } from 'react'
import { Plus, Users, Pencil, Trash2, X, RefreshCw, Search } from 'lucide-react'
import toast from 'react-hot-toast'
import { beneficiaryApi } from '../../api/beneficiaryApi'
import { formatDate } from '../../utils/formatters'

const emptyForm = {
  beneficiaryName: '',
  accountNumber: '',
  ifscCode: 'SIMU0000001',
  nickname: ''
}

export default function BeneficiariesPage() {
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(false)
  const [search, setSearch] = useState('')
  const [showForm, setShowForm] = useState(false)
  const [editing, setEditing] = useState(null)
  const [deleting, setDeleting] = useState(null)
  const [saving, setSaving] = useState(false)
  const [form, setForm] = useState(emptyForm)
  const lock = useRef(false)

  async function load() {
    setLoading(true)
    setError(false)

    try {
      const { data } = await beneficiaryApi.getAll()
      setItems(data)
    } catch {
      setError(true)
      toast.error('Unable to load beneficiaries')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  function openAdd() {
    setEditing(null)
    setForm({ ...emptyForm })
    setShowForm(true)
  }

  function openEdit(item) {
    setEditing(item.id)
    setForm({
      beneficiaryName: item.beneficiaryName,
      accountNumber: item.accountNumber,
      ifscCode: item.ifscCode,
      nickname: item.nickname || ''
    })
    setShowForm(true)
  }

  function updateField(event) {
    const { name, value } = event.target

    setForm(previous => ({
      ...previous,
      [name]: name === 'ifscCode'
        ? value.toUpperCase()
        : value
    }))
  }

  async function save(event) {
    event.preventDefault()

    if (lock.current) return

    const payload = {
      beneficiaryName: form.beneficiaryName.trim(),
      accountNumber: form.accountNumber.trim(),
      ifscCode: form.ifscCode.trim().toUpperCase(),
      nickname: form.nickname.trim()
    }

    if (!payload.beneficiaryName) {
      toast.error('Enter beneficiary name')
      return
    }

    if (!/^\d{16}$/.test(payload.accountNumber)) {
      toast.error('Account number must contain 16 digits')
      return
    }

    if (!/^[A-Z]{4}0[A-Z0-9]{6}$/.test(payload.ifscCode)) {
      toast.error('Enter a valid IFSC code')
      return
    }

    lock.current = true
    setSaving(true)

    try {
      if (editing !== null) {
        await beneficiaryApi.update(editing, payload)
        toast.success('Beneficiary updated successfully')
      } else {
        await beneficiaryApi.create(payload)
        toast.success('Beneficiary added successfully')
      }

      setShowForm(false)
      await load()

    } catch (error) {
      toast.error(
        error.response?.data?.message ||
        error.response?.data?.detail ||
        'Unable to save beneficiary'
      )
    } finally {
      setSaving(false)
      lock.current = false
    }
  }

  async function remove() {
    if (!deleting || lock.current) return

    lock.current = true
    setSaving(true)

    try {
      await beneficiaryApi.remove(deleting.id)
      setDeleting(null)
      toast.success('Beneficiary deleted successfully')
      await load()

    } catch (error) {
      toast.error(
        error.response?.data?.message ||
        'Unable to delete beneficiary'
      )
    } finally {
      setSaving(false)
      lock.current = false
    }
  }

  const filtered = items.filter(item =>
    [
      item.beneficiaryName,
      item.accountNumber,
      item.nickname,
      item.ifscCode
    ].some(value =>
      String(value || '').toLowerCase()
        .includes(search.toLowerCase())
    )
  )

  return (
    <section>
      <div className="page-heading heading-actions">
        <div>
          <h1>Beneficiaries</h1>
          <p>Manage your saved fund transfer recipients.</p>
        </div>

        <button
          className="primary-button compact-button"
          onClick={openAdd}
        >
          <Plus size={19} />
          Add Beneficiary
        </button>
      </div>

      <div className="info-banner">
        Add a beneficiary before transferring money to another account.
      </div>

      <div className="panel management-toolbar">
        <div className="search-field">
          <Search size={19} />
          <input
            aria-label="Search beneficiaries"
            placeholder="Search beneficiaries..."
            value={search}
            onChange={e => setSearch(e.target.value)}
          />
        </div>

        <button
          className="secondary-button"
          onClick={load}
          disabled={loading}
        >
          <RefreshCw size={16} />
          Refresh
        </button>
      </div>

      {loading ? (
        <div className="panel">Loading beneficiaries...</div>
      ) : error ? (
        <div className="panel">
          <p>Unable to load beneficiaries.</p>
          <button className="secondary-button" onClick={load}>
            Retry
          </button>
        </div>
      ) : filtered.length === 0 ? (
        <div className="panel empty-state">
          <Users size={45} />
          <h2>{search ? 'No matching beneficiaries' : 'No beneficiaries yet'}</h2>
          <p>Add a recipient to start transferring simulated money.</p>
        </div>
      ) : (
        <div className="beneficiaries-grid">
          {filtered.map(item => (
            <div className="panel beneficiary-card" key={item.id}>
              <div className="beneficiary-heading">
                <div className="beneficiary-avatar">
                  {item.beneficiaryName.slice(0, 2).toUpperCase()}
                </div>

                <div>
                  <h3>{item.beneficiaryName}</h3>
                  <small>{item.nickname || 'Bank beneficiary'}</small>
                </div>
              </div>

              <div className="receipt-details">
                <div className="receipt-row">
                  <span>Account Number</span>
                  <strong>{item.accountNumber}</strong>
                </div>

                <div className="receipt-row">
                  <span>IFSC Code</span>
                  <strong>{item.ifscCode}</strong>
                </div>

                <div className="receipt-row">
                  <span>Added On</span>
                  <strong>{formatDate(item.createdAt)}</strong>
                </div>
              </div>

              <div className="management-actions">
                <button
                  className="secondary-button"
                  onClick={() => openEdit(item)}
                >
                  <Pencil size={15} />
                  Edit
                </button>

                <button
                  className="secondary-button danger-button"
                  onClick={() => setDeleting(item)}
                >
                  <Trash2 size={15} />
                  Delete
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {showForm && (
        <div className="modal-overlay">
          <div className="bank-modal" role="dialog" aria-modal="true"
            aria-labelledby="beneficiary-title">

            <div className="modal-heading">
              <h2 id="beneficiary-title">
                {editing !== null ? 'Edit Beneficiary' : 'Add Beneficiary'}
              </h2>

              <button className="icon-button"
                disabled={saving}
                aria-label="Close"
                onClick={() => setShowForm(false)}>
                <X size={22} />
              </button>
            </div>

            <form onSubmit={save} className="management-form">
              <div className="field">
                <label htmlFor="beneficiaryName">Beneficiary Name</label>
                <input id="beneficiaryName"
                  name="beneficiaryName"
                  value={form.beneficiaryName}
                  onChange={updateField}
                  maxLength={100}
                  required />
              </div>

              <div className="field">
                <label htmlFor="accountNumber">Account Number</label>
                <input id="accountNumber"
                  name="accountNumber"
                  value={form.accountNumber}
                  onChange={updateField}
                  inputMode="numeric"
                  maxLength={16}
                  required />
              </div>

              <div className="field">
                <label htmlFor="ifscCode">IFSC Code</label>
                <input id="ifscCode"
                  name="ifscCode"
                  value={form.ifscCode}
                  onChange={updateField}
                  maxLength={11}
                  required />
              </div>

              <div className="field">
                <label htmlFor="nickname">Nickname (Optional)</label>
                <input id="nickname"
                  name="nickname"
                  value={form.nickname}
                  onChange={updateField}
                  maxLength={50} />
              </div>

              <button className="primary-button" disabled={saving}>
                {saving ? 'Saving...' : 'Save Beneficiary'}
              </button>
            </form>
          </div>
        </div>
      )}

      {deleting && (
        <div className="modal-overlay">
          <div className="bank-modal" role="dialog" aria-modal="true"
            aria-labelledby="delete-title">

            <h2 id="delete-title">Delete Beneficiary?</h2>

            <p>
              Remove {deleting.beneficiaryName} from your saved recipients?
              Previous transactions will not be deleted.
            </p>

            <button className="primary-button delete-confirm"
              disabled={saving}
              onClick={remove}>
              {saving ? 'Deleting...' : 'Delete Beneficiary'}
            </button>

            <button className="secondary-button cancel-button"
              disabled={saving}
              onClick={() => setDeleting(null)}>
              Cancel
            </button>
          </div>
        </div>
      )}
    </section>
  )
}
