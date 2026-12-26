import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  Users, Landmark, Wallet, History,
  ArrowDownToLine, ArrowUpFromLine,
  ArrowLeftRight, ShieldCheck, Download,
  RefreshCw
} from 'lucide-react'
import toast from 'react-hot-toast'
import { adminApi } from '../../api/adminApi'
import {
  formatMoney,
  formatDateTime,
  totalBalance
} from '../../utils/formatters'

export function downloadCsv(filename, headings, rows) {
  function cell(value) {
    let text = String(value ?? '')
    if (/^[\s]*[=+\-@]/.test(text)) {
      text = "'" + text
    }
    return '"' + text.replace(/"/g, '""') + '"'
  }

  const csv = [headings, ...rows]
    .map(row => row.map(cell).join(','))
    .join('\r\n')

  const url = URL.createObjectURL(
    new Blob(['\uFEFF', csv], {
      type: 'text/csv;charset=utf-8'
    })
  )

  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  link.remove()

  setTimeout(() => URL.revokeObjectURL(url), 1000)
}

export function normalize(item) {
  const result = { ...item }

  Object.entries(item).forEach(([key, value]) => {
    result[key.replace(/_([a-z])/g,
      (_, letter) => letter.toUpperCase())] = value
  })

  return result
}

function Metric({ label, value, icon: Icon, path }) {
  const content = (
    <>
      <div className="admin-metric-icon">
        <Icon size={23} />
      </div>
      <small>{label}</small>
      <h2>{value}</h2>
    </>
  )

  return path ? (
    <Link className="admin-metric" to={path}>
      {content}
    </Link>
  ) : (
    <div className="admin-metric">{content}</div>
  )
}

export default function AdminDashboard({ reportsOnly = false }) {
  const [data, setData] = useState({
    customers: [],
    accounts: [],
    transactions: [],
    transfers: [],
    notifications: []
  })

  const [loading, setLoading] = useState(true)
  const [errors, setErrors] = useState([])

  async function load() {
    setLoading(true)

    const names = [
      'customers', 'accounts', 'transactions',
      'transfers', 'notifications'
    ]

    const results = await Promise.allSettled(
      names.map(name => adminApi[name]())
    )

    const next = {}
    const failed = []

    results.forEach((result, index) => {
      const name = names[index]

      if (result.status === 'fulfilled' &&
          Array.isArray(result.value.data)) {
        next[name] = result.value.data.map(normalize)
      } else {
        next[name] = []
        failed.push(name)
      }
    })

    setData(next)
    setErrors(failed)
    setLoading(false)
  }

  useEffect(() => {
    load()
  }, [])

  function sum(type, entry) {
    return totalBalance(
      data.transactions.filter(item =>
        item.transactionType === type &&
        item.entryType === entry &&
        item.status === 'SUCCESS'
      ).map(item => ({ balance: item.amount }))
    )
  }

  const deposits = sum('DEPOSIT', 'CREDIT')
  const withdrawals = sum('WITHDRAWAL', 'DEBIT')
  const transfers = sum('TRANSFER', 'DEBIT')
  const balance = totalBalance(data.accounts)

  const activeCustomers = data.customers.filter(
    item => item.status === 'ACTIVE'
  ).length

  const activeAccounts = data.accounts.filter(
    item => item.status === 'ACTIVE'
  ).length

  const successfulTransfers = data.transfers.filter(
    item => item.status === 'SUCCESS'
  ).length

  const pendingTransfers = data.transfers.filter(
    item => ['PENDING', 'PROCESSING'].includes(item.status)
  ).length

  const failedTransfers = data.transfers.filter(
    item => item.status === 'FAILED'
  ).length

  const summary = [
    ['Active Customers', activeCustomers, 'customers'],
    ['Active Accounts', activeAccounts, 'accounts'],
    ['Successful Transfers', successfulTransfers, 'transfers'],
    ['Pending Transfers', pendingTransfers, 'transfers'],
    ['Failed Transfers', failedTransfers, 'transfers'],
    ['Notifications', data.notifications.length, 'notifications']
  ]

  function display(value, source, money = false) {
    if (loading) return 'Loading...'
    if (errors.includes(source)) return 'Unavailable'
    return money ? formatMoney(value) : value
  }

  function exportReport() {
    downloadCsv(
      'banking-financial-report.csv',
      ['Metric', 'Value'],
      [
        ['Generated At', new Date().toISOString()],
        ['Total Customers', data.customers.length],
        ['Total Accounts', data.accounts.length],
        ['Total Account Balances', balance],
        ['Total Transactions', data.transactions.length],
        ['Total Deposits', deposits],
        ['Total Withdrawals', withdrawals],
        ['Total Transfer Volume', transfers],
        ...summary.map(item => [item[0], item[1]])
      ]
    )

    toast.success('Financial report downloaded')
  }

  const maximum = Math.max(deposits, withdrawals, transfers, 1)

  return (
    <section>
      <div className="welcome-banner">
        <div>
          <span>ADMINISTRATION PORTAL</span>
          <h1>{reportsOnly ? 'Financial Reports' : 'Admin Dashboard'}</h1>
          <p>Monitor and manage banking operations.</p>
        </div>
        <ShieldCheck size={65} />
      </div>

      <div className="admin-heading">
        <div>
          <h2>Banking Overview</h2>
          <p>Live data from banking microservices</p>
        </div>

        <div className="admin-actions">
          <button className="admin-button" onClick={load}
            disabled={loading}>
            <RefreshCw size={16} /> Refresh
          </button>

          <button className="admin-button admin-primary"
            onClick={exportReport}
            disabled={loading || errors.length > 0}>
            <Download size={16} /> Export Report
          </button>
        </div>
      </div>

      {errors.length > 0 && (
        <div className="admin-warning">
          Unavailable services: {errors.join(', ')}
        </div>
      )}

      <div className="admin-metrics">
        <Metric label="Total Customers" icon={Users}
          value={display(data.customers.length, 'customers')}
          path="/admin/customers" />

        <Metric label="Total Accounts" icon={Landmark}
          value={display(data.accounts.length, 'accounts')}
          path="/admin/accounts" />

        <Metric label="Total Account Balances" icon={Wallet}
          value={display(balance, 'accounts', true)} />

        <Metric label="Total Transactions" icon={History}
          value={display(data.transactions.length, 'transactions')}
          path="/admin/transactions" />
      </div>

      <div className="admin-heading">
        <h2>Financial Activity</h2>
      </div>

      <div className="admin-metrics">
        <Metric label="Total Deposits" icon={ArrowDownToLine}
          value={display(deposits, 'transactions', true)} />

        <Metric label="Total Withdrawals" icon={ArrowUpFromLine}
          value={display(withdrawals, 'transactions', true)} />

        <Metric label="Transfer Volume" icon={ArrowLeftRight}
          value={display(transfers, 'transactions', true)} />
      </div>

      <div className="admin-report-grid">
        <div className="admin-panel">
          <h3>Transaction Volume</h3>

          {loading ? <p>Loading...</p> :
            errors.includes('transactions') ?
            <p>Transaction data unavailable.</p> :
            [
              ['Deposits', deposits, '#0d9488'],
              ['Withdrawals', withdrawals, '#d97706'],
              ['Fund Transfers', transfers, '#4338ca']
            ].map(([label, amount, color]) => (
              <div className="admin-chart-row" key={label}>
                <div className="admin-detail">
                  <span>{label}</span>
                  <strong>{formatMoney(amount)}</strong>
                </div>

                <div className="admin-bar-track">
                  <div className="admin-bar"
                    style={{
                      width: String(amount / maximum * 100) + '%',
                      backgroundColor: color
                    }} />
                </div>
              </div>
            ))
          }

          <small>Transfers are counted once using debit entries.</small>
        </div>

        <div className="admin-panel">
          <h3>System Summary</h3>

          {summary.map(([label, value, source]) => (
            <div className="admin-detail" key={label}>
              <span>{label}</span>
              <strong>{display(value, source)}</strong>
            </div>
          ))}
        </div>
      </div>

      {!reportsOnly && (
        <>
          <div className="admin-heading">
            <h2>Recent Transactions</h2>
            <Link to="/admin/transactions">View All</Link>
          </div>

          <div className="admin-panel admin-table-scroll">
            {loading ? <p>Loading...</p> :
              errors.includes('transactions') ?
              <p>Transaction data unavailable.</p> :
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>Account</th>
                    <th>Type</th>
                    <th>Entry</th>
                    <th>Amount</th>
                    <th>Date</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {data.transactions.slice(0, 8).map(item => (
                    <tr key={item.id}>
                      <td>{item.accountNumber}</td>
                      <td>{item.transactionType}</td>
                      <td>{item.entryType}</td>
                      <td>{formatMoney(item.amount)}</td>
                      <td>{formatDateTime(item.transactionDate)}</td>
                      <td>{item.status}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            }
          </div>
        </>
      )}
    </section>
  )
}
