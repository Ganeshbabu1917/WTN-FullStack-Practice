import { useEffect, useState, useRef } from 'react'
import { Download, RefreshCw, Search, X } from 'lucide-react'
import toast from 'react-hot-toast'
import { adminApi } from '../../api/adminApi'
import {
  formatMoney,
  formatDateTime
} from '../../utils/formatters'
import { downloadCsv, normalize } from './AdminDashboard'

const configs = {
  customers: {
    title: 'Customer Management',
    statuses: ['ACTIVE', 'INACTIVE', 'BLOCKED'],
    columns: [
      ['id', 'Customer ID'],
      ['fullName', 'Full Name'],
      ['email', 'Email'],
      ['phone', 'Phone'],
      ['status', 'Status'],
      ['createdAt', 'Registered On']
    ]
  },

  accounts: {
    title: 'Account Management',
    statuses: ['ACTIVE', 'BLOCKED', 'CLOSED'],
    columns: [
      ['accountNumber', 'Account Number'],
      ['customerId', 'Customer ID'],
      ['accountType', 'Account Type'],
      ['balance', 'Balance'],
      ['ifscCode', 'IFSC'],
      ['status', 'Status']
    ]
  },

  transactions: {
    title: 'Transaction Management',
    statuses: ['SUCCESS'],
    columns: [
      ['reference', 'Reference'],
      ['accountNumber', 'Account'],
      ['transactionType', 'Type'],
      ['entryType', 'Entry'],
      ['amount', 'Amount'],
      ['balanceAfter', 'Balance After'],
      ['status', 'Status'],
      ['transactionDate', 'Date']
    ]
  },

  transfers: {
    title: 'Fund Transfer Monitoring',
    statuses: ['PENDING', 'PROCESSING', 'SUCCESS', 'FAILED'],
    columns: [
      ['transactionReference', 'Reference'],
      ['customerId', 'Customer ID'],
      ['senderAccountNumber', 'Sender'],
      ['receiverAccountNumber', 'Receiver'],
      ['amount', 'Amount'],
      ['status', 'Status'],
      ['createdAt', 'Created On']
    ]
  },

  notifications: {
    title: 'Notification Monitoring',
    statuses: ['READ', 'UNREAD'],
    columns: [
      ['id', 'ID'],
      ['customerId', 'Customer ID'],
      ['notificationType', 'Type'],
      ['title', 'Title'],
      ['status', 'Status'],
      ['createdAt', 'Created On']
    ]
  }
}

function display(key, value) {
  if (value == null || value === '') return '-'

  if ([
    'amount', 'balance', 'balanceBefore',
    'balanceAfter', 'senderBalance', 'receiverBalance'
  ].includes(key)) {
    return formatMoney(value)
  }

  if ([
    'createdAt', 'updatedAt', 'completedAt',
    'transactionDate', 'readAt'
  ].includes(key)) {
    return formatDateTime(value)
  }

  return String(value)
}

function Status({ value }) {
  const color = ['ACTIVE', 'SUCCESS', 'READ'].includes(value)
    ? 'positive'
    : ['BLOCKED', 'CLOSED', 'FAILED'].includes(value)
      ? 'negative' : 'neutral'

  return (
    <span className={'admin-status ' + color}>
      {value || '-'}
    </span>
  )
}

export default function AdminManagementPage({ mode }) {
  const config = configs[mode]
  const manageable = ['customers', 'accounts'].includes(mode)

  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(false)
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState('ALL')
  const [page, setPage] = useState(1)
  const [selected, setSelected] = useState(null)
  const [editing, setEditing] = useState(null)
  const [nextStatus, setNextStatus] = useState('')
  const [saving, setSaving] = useState(false)

  const lock = useRef(false)
  const pageSize = 10

  async function load() {
    setLoading(true)
    setError(false)

    try {
      const response = await adminApi[mode]()

      if (!Array.isArray(response.data)) {
        throw new Error('Unexpected response')
      }

      setItems(response.data.map(normalize))
    } catch {
      setError(true)
      toast.error('Unable to load records')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [mode])

  useEffect(() => {
    setPage(1)
  }, [search, status])

  const filtered = items.filter(item => {
    const matchesStatus =
      status === 'ALL' || item.status === status

    const matchesSearch = config.columns.some(([key]) =>
      String(item[key] ?? '').toLowerCase()
        .includes(search.toLowerCase())
    )

    return matchesStatus && matchesSearch
  })

  const pages = Math.max(1, Math.ceil(filtered.length / pageSize))
  const currentPage = Math.min(page, pages)

  const visible = filtered.slice(
    (currentPage - 1) * pageSize,
    currentPage * pageSize
  )

  async function updateStatus() {
    if (!editing || lock.current ||
        nextStatus === editing.status) return

    lock.current = true
    setSaving(true)

    try {
      if (mode === 'customers') {
        await adminApi.updateCustomer(editing.id, nextStatus)
      } else {
        await adminApi.updateAccount(
          editing.accountNumber, nextStatus
        )
      }

      setEditing(null)
      toast.success('Status updated successfully')
      await load()

    } catch (err) {
      toast.error(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        'Unable to update status'
      )
    } finally {
      lock.current = false
      setSaving(false)
    }
  }

  function exportRecords() {
    downloadCsv(
      'banking-' + mode + '.csv',
      config.columns.map(column => column[1]),
      filtered.map(item =>
        config.columns.map(column => item[column[0]])
      )
    )

    toast.success('Report downloaded')
  }

  return (
    <section>
      <div className="admin-heading">
        <div>
          <h1>{config.title}</h1>
          <p>Monitor and manage banking records.</p>
        </div>

        <button className="admin-button admin-primary"
          onClick={exportRecords}
          disabled={loading || error || !filtered.length}>
          <Download size={17} /> Export CSV
        </button>
      </div>

      <div className="admin-metrics">
        <div className="admin-metric">
          <small>Total Records</small>
          <h2>{loading || error ? '-' : items.length}</h2>
        </div>

        {config.statuses.map(value => (
          <div className="admin-metric" key={value}>
            <small>{value}</small>
            <h2>{
              loading || error ? '-' :
              items.filter(item => item.status === value).length
            }</h2>
          </div>
        ))}
      </div>

      <div className="admin-panel">
        <div className="admin-toolbar">
          <div className="admin-search">
            <Search size={18} />
            <input
              aria-label="Search records"
              placeholder="Search records..."
              value={search}
              onChange={e => setSearch(e.target.value)}
            />
          </div>

          <div className="admin-actions">
            <select className="admin-select"
              aria-label="Filter status"
              value={status}
              onChange={e => setStatus(e.target.value)}>
              <option value="ALL">All Statuses</option>
              {config.statuses.map(value => (
                <option key={value} value={value}>{value}</option>
              ))}
            </select>

            <button className="admin-button"
              onClick={load} disabled={loading}>
              <RefreshCw size={16} /> Refresh
            </button>
          </div>
        </div>

        {loading ? <p>Loading records...</p> :
          error ? <p>Unable to load records.</p> :
          !filtered.length ? <p>No records found.</p> :
          <>
            <div className="admin-table-scroll">
              <table className="admin-table">
                <thead>
                  <tr>
                    {config.columns.map(([key, label]) => (
                      <th key={key}>{label}</th>
                    ))}
                    <th>Actions</th>
                  </tr>
                </thead>

                <tbody>
                  {visible.map((item, index) => (
                    <tr key={item.id ?? item.transactionReference ?? index}>
                      {config.columns.map(([key]) => (
                        <td key={key}>
                          {key === 'status'
                            ? <Status value={item[key]} />
                            : display(key, item[key])}
                        </td>
                      ))}

                      <td>
                        <div className="admin-actions">
                          <button className="admin-button"
                            onClick={() => setSelected(item)}>
                            View
                          </button>

                          {manageable && (
                            <button className="admin-button"
                              disabled={item.status === 'CLOSED'}
                              onClick={() => {
                                setEditing(item)
                                setNextStatus(item.status)
                              }}>
                              Manage
                            </button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="admin-pagination">
              <button className="admin-button"
                disabled={currentPage === 1}
                onClick={() => setPage(currentPage - 1)}>
                Previous
              </button>

              <span>
                {filtered.length} records | Page {currentPage} of {pages}
              </span>

              <button className="admin-button"
                disabled={currentPage === pages}
                onClick={() => setPage(currentPage + 1)}>
                Next
              </button>
            </div>
          </>
        }
      </div>

      {selected && (
        <div className="admin-overlay">
          <div className="admin-modal" role="dialog"
            aria-modal="true" aria-label="Record details">

            <div className="admin-heading">
              <h2>Record Details</h2>
              <button className="admin-button"
                aria-label="Close"
                onClick={() => setSelected(null)}>
                <X size={20} />
              </button>
            </div>

            {Object.entries(selected)
              .filter(([key]) =>
                !key.includes('_') &&
                !/password|secret|token|idempotencyKey/i.test(key)
              )
              .map(([key, value]) => (
                <div className="admin-detail" key={key}>
                  <span>{key.replace(/([A-Z])/g, ' $1')}</span>
                  <strong>{display(key, value)}</strong>
                </div>
              ))}
          </div>
        </div>
      )}

      {editing && (
        <div className="admin-overlay">
          <div className="admin-modal" role="dialog"
            aria-modal="true" aria-label="Update status">

            <div className="admin-heading">
              <h2>Update Status</h2>
              <button className="admin-button"
                disabled={saving}
                aria-label="Close"
                onClick={() => setEditing(null)}>
                <X size={20} />
              </button>
            </div>

            <div className="admin-detail">
              <span>Record</span>
              <strong>
                {editing.fullName || editing.accountNumber}
              </strong>
            </div>

            <div className="admin-detail">
              <span>Current Status</span>
              <Status value={editing.status} />
            </div>

            <label htmlFor="newStatus">New Status</label>

            <select id="newStatus"
              className="admin-select admin-full"
              value={nextStatus}
              disabled={saving}
              onChange={e => setNextStatus(e.target.value)}>
              {config.statuses.map(value => (
                <option key={value} value={value}>{value}</option>
              ))}
            </select>

            <div className="admin-warning">
              {nextStatus === 'CLOSED'
                ? 'Account closure is permanent. Balance must be zero.'
                : 'Changing status may restrict banking operations.'}
            </div>

            <button className="admin-button admin-primary admin-full"
              disabled={
                saving ||
                nextStatus === editing.status ||
                (mode === 'accounts' &&
                  nextStatus === 'CLOSED' &&
                  Number(editing.balance) !== 0)
              }
              onClick={updateStatus}>
              {saving ? 'Updating...' : 'Confirm Status Change'}
            </button>

            <button className="admin-button admin-full"
              disabled={saving}
              onClick={() => setEditing(null)}>
              Cancel
            </button>
          </div>
        </div>
      )}
    </section>
  )
}
