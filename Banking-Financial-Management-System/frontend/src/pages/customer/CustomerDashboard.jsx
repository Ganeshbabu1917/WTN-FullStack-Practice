import { useEffect, useState } from 'react'

import {
  Wallet,
  Landmark,
  ArrowLeftRight,
  ArrowDownToLine,
  ArrowUpFromLine,
  Users,
  Bell,
  History,
  RefreshCw,
  Plus
} from 'lucide-react'

import { Link } from 'react-router-dom'

import { useAuth } from '../../context/AuthContext'
import { accountApi } from '../../api/accountApi'
import { transactionApi } from '../../api/transactionApi'
import { notificationApi } from '../../api/notificationApi'

import {
  formatMoney,
  formatDateTime,
  maskAccount,
  totalBalance
} from '../../utils/formatters'

const actions = [
  { title: 'Deposit', path: 'deposit', icon: ArrowDownToLine },
  { title: 'Withdraw', path: 'withdraw', icon: ArrowUpFromLine },
  { title: 'Fund Transfer', path: 'transfer', icon: ArrowLeftRight },
  { title: 'Beneficiaries', path: 'beneficiaries', icon: Users }
]

export default function CustomerDashboard() {

  const { user } = useAuth()

  const [accounts, setAccounts] = useState([])
  const [transactions, setTransactions] = useState([])
  const [unreadCount, setUnreadCount] = useState(0)

  const [loading, setLoading] = useState(true)
  const [errors, setErrors] = useState([])

  async function loadDashboard() {

    setLoading(true)
    setErrors([])

    const results = await Promise.allSettled([
      accountApi.getAccounts(),
      transactionApi.getTransactions(),
      notificationApi.getUnreadCount()
    ])

    const failed = []

    if (results[0].status === 'fulfilled') {
      setAccounts(results[0].value.data)
    } else {
      failed.push('Accounts')
    }

    if (results[1].status === 'fulfilled') {
      setTransactions(results[1].value.data)
    } else {
      failed.push('Transactions')
    }

    if (results[2].status === 'fulfilled') {
      setUnreadCount(results[2].value.data.unreadCount)
    } else {
      failed.push('Notifications')
    }

    setErrors(failed)
    setLoading(false)
  }

  useEffect(() => {
    loadDashboard()
  }, [])

  return (
    <section>

      <div className="welcome-banner">
        <div>
          <span>CUSTOMER BANKING PORTAL</span>
          <h1>Welcome, {user?.fullName}!</h1>
          <p>Manage your accounts and finances in one place.</p>
        </div>

        <Wallet size={65} />
      </div>

      <div className="page-heading heading-actions">
        <div>
          <h2>Financial Overview</h2>
          <p>Your latest banking information.</p>
        </div>

        <button
          className="secondary-button"
          onClick={loadDashboard}
          disabled={loading}
        >
          <RefreshCw size={16} />
          Refresh
        </button>
      </div>

      {errors.length > 0 && (
        <div className="info-banner">
          Unable to refresh: {errors.join(', ')}.
          Please try again.
        </div>
      )}

      <div className="summary-grid dashboard-summary">

        <div className="panel summary-card">
          <div className="action-icon">
            <Wallet size={23} />
          </div>
          <small>Total Balance</small>
          <h2>{
            loading ? '...' :
            errors.includes('Accounts') ? 'Unavailable' :
            formatMoney(totalBalance(accounts))
          }</h2>
        </div>

        <Link
          to="/customer/accounts"
          className="panel summary-card"
        >
          <div className="action-icon">
            <Landmark size={23} />
          </div>
          <small>Bank Accounts</small>
          <h2>{
            loading ? '...' :
            errors.includes('Accounts') ? '-' :
            accounts.length
          }</h2>
        </Link>

        <Link
          to="/customer/transactions"
          className="panel summary-card"
        >
          <div className="action-icon">
            <History size={23} />
          </div>
          <small>Transactions</small>
          <h2>{
            loading ? '...' :
            errors.includes('Transactions') ? '-' :
            transactions.length
          }</h2>
        </Link>

        <Link
          to="/customer/notifications"
          className="panel summary-card"
        >
          <div className="action-icon">
            <Bell size={23} />
          </div>
          <small>Unread Notifications</small>
          <h2>{
            loading ? '...' :
            errors.includes('Notifications') ? '-' :
            unreadCount
          }</h2>
        </Link>

      </div>

      <div className="page-heading">
        <h2>Quick Actions</h2>
      </div>

      <div className="quick-actions-grid">
        {actions.map(action => {
          const Icon = action.icon

          return (
            <Link
              key={action.path}
              to={`/customer/${action.path}`}
              className="panel quick-action"
            >
              <div className="action-icon">
                <Icon size={24} />
              </div>
              <strong>{action.title}</strong>
            </Link>
          )
        })}
      </div>

      <div className="page-heading heading-actions">
        <h2>My Accounts</h2>
        <Link to="/customer/accounts">View All</Link>
      </div>

      <div className="panel">

        {loading ? (
          <p>Loading accounts...</p>
        ) : errors.includes('Accounts') ? (
          <p>Account information is unavailable.</p>
        ) : accounts.length === 0 ? (
          <div className="empty-state">
            <Landmark size={40} />
            <h3>No bank accounts yet</h3>
            <Link
              className="primary-button compact-button"
              to="/customer/accounts"
            >
              <Plus size={18} />
              Open Your First Account
            </Link>
          </div>
        ) : (
          accounts.slice(0, 4).map(account => (
            <div className="account-list-row" key={account.id}>

              <div className="action-icon">
                <Landmark size={21} />
              </div>

              <div className="account-list-info">
                <strong>{account.accountType} Account</strong>
                <small>{maskAccount(account.accountNumber)}</small>
              </div>

              <div className="account-list-balance">
                <strong>{formatMoney(account.balance)}</strong>
                <small>{account.status}</small>
              </div>

            </div>
          ))
        )}

      </div>

      <div className="page-heading heading-actions">
        <h2>Recent Transactions</h2>
        <Link to="/customer/transactions">View All</Link>
      </div>

      <div className="panel table-panel">

        {loading ? (
          <p>Loading transactions...</p>
        ) : errors.includes('Transactions') ? (
          <p>Transaction information is unavailable.</p>
        ) : transactions.length === 0 ? (
          <div className="empty-state">
            <History size={40} />
            <h3>No transactions yet</h3>
            <p>Your recent transactions will appear here.</p>
          </div>
        ) : (
          <div className="table-scroll">

            <table className="bank-table">

              <thead>
                <tr>
                  <th>Transaction</th>
                  <th>Account</th>
                  <th>Date</th>
                  <th>Amount</th>
                  <th>Status</th>
                </tr>
              </thead>

              <tbody>
                {transactions.slice(0, 5).map(transaction => (
                  <tr key={transaction.id}>
                    <td>
                      <strong>{transaction.transactionType}</strong>
                      <small>{transaction.entryType}</small>
                    </td>

                    <td>
                      {maskAccount(transaction.accountNumber)}
                    </td>

                    <td>
                      {formatDateTime(transaction.transactionDate)}
                    </td>

                    <td className={
                      transaction.entryType === 'CREDIT'
                        ? 'credit-amount'
                        : 'debit-amount'
                    }>
                      {transaction.entryType === 'CREDIT' ? '+' : '-'}
                      {formatMoney(transaction.amount)}
                    </td>

                    <td>
                      <span className="success-status">
                        {transaction.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>

            </table>
          </div>
        )}

      </div>

    </section>
  )
}
