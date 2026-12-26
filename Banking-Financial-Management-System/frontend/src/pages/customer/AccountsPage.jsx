import { useEffect, useState } from 'react'

import {
  Plus,
  Wallet,
  Landmark,
  RefreshCw,
  X
} from 'lucide-react'

import toast from 'react-hot-toast'

import { accountApi } from '../../api/accountApi'
import AccountCard from '../../components/common/AccountCard'

import {
  formatMoney,
  totalBalance
} from '../../utils/formatters'

export default function AccountsPage() {

  const [accounts, setAccounts] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(false)

  const [showCreate, setShowCreate] = useState(false)
  const [accountType, setAccountType] = useState('SAVINGS')
  const [creating, setCreating] = useState(false)
  const [refreshing, setRefreshing] = useState(null)

  async function loadAccounts() {
    setLoading(true)
    setError(false)

    try {
      const { data } = await accountApi.getAccounts()

      setAccounts(data)
    } catch (error) {
      setError(true)

      toast.error(
        error.response?.data?.message ||
        'Unable to load bank accounts'
      )
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadAccounts()
  }, [])

  async function createAccount(event) {
    event.preventDefault()

    if (creating) return

    setCreating(true)

    try {
      const { data } =
        await accountApi.createAccount(accountType)

      setAccounts(previous => [...previous, data])
      setShowCreate(false)

      toast.success('Bank account created successfully')

    } catch (error) {
      toast.error(
        error.response?.data?.message ||
        'Unable to create account. Check My Accounts before retrying.'
      )
    } finally {
      setCreating(false)
    }
  }

  async function refreshBalance(accountNumber) {
    setRefreshing(accountNumber)

    try {
      const { data } =
        await accountApi.getBalance(accountNumber)

      setAccounts(previous =>
        previous.map(account =>
          account.accountNumber === accountNumber
            ? { ...account, balance: data.balance }
            : account
        )
      )

      toast.success('Balance refreshed')

    } catch (error) {
      toast.error(
        error.response?.data?.message ||
        'Unable to refresh balance'
      )
    } finally {
      setRefreshing(null)
    }
  }

  return (
    <section>

      <div className="page-heading heading-actions">
        <div>
          <h1>My Accounts</h1>
          <p>Manage your savings and current accounts.</p>
        </div>

        <button
          className="primary-button compact-button"
          onClick={() => setShowCreate(true)}
        >
          <Plus size={19} />
          Open New Account
        </button>
      </div>

      {loading ? (
        <div className="panel">Loading your accounts...</div>
      ) : error ? (
        <div className="panel">
          <h3>Unable to load accounts</h3>
          <button
            className="secondary-button"
            onClick={loadAccounts}
          >
            Retry
          </button>
        </div>
      ) : (
        <>
          <div className="summary-grid">

            <div className="panel summary-card">
              <div className="action-icon">
                <Wallet size={23} />
              </div>
              <small>Total Balance</small>
              <h2>{formatMoney(totalBalance(accounts))}</h2>
            </div>

            <div className="panel summary-card">
              <div className="action-icon">
                <Landmark size={23} />
              </div>
              <small>Total Accounts</small>
              <h2>{accounts.length}</h2>
            </div>

            <div className="panel summary-card">
              <div className="action-icon">
                <Landmark size={23} />
              </div>
              <small>Active Accounts</small>
              <h2>{
                accounts.filter(
                  account => account.status === 'ACTIVE'
                ).length
              }</h2>
            </div>

          </div>

          <div className="page-heading heading-actions">
            <h2>Your Bank Accounts</h2>

            <button
              className="secondary-button"
              onClick={loadAccounts}
            >
              <RefreshCw size={16} />
              Refresh All
            </button>
          </div>

          {accounts.length === 0 ? (
            <div className="panel empty-state">
              <Landmark size={48} />
              <h2>No bank accounts yet</h2>
              <p>Open your first simulated bank account.</p>

              <button
                className="primary-button compact-button"
                onClick={() => setShowCreate(true)}
              >
                Open Bank Account
              </button>
            </div>
          ) : (
            <div className="accounts-grid">
              {accounts.map(account => (
                <AccountCard
                  key={account.id}
                  account={account}
                  onRefresh={refreshBalance}
                  refreshing={
                    refreshing === account.accountNumber
                  }
                />
              ))}
            </div>
          )}
        </>
      )}

      {showCreate && (
        <div className="modal-overlay">

          <div
            className="bank-modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="create-account-title"
          >

            <div className="modal-heading">
              <h2 id="create-account-title">
                Open New Account
              </h2>

              <button
                className="icon-button"
                disabled={creating}
                onClick={() => setShowCreate(false)}
                aria-label="Close"
              >
                <X size={22} />
              </button>
            </div>

            <p>Select the type of bank account you want to open.</p>

            <form onSubmit={createAccount}>

              <label className={
                `account-option ${
                  accountType === 'SAVINGS' ? 'selected' : ''
                }`
              }>
                <input
                  type="radio"
                  name="accountType"
                  value="SAVINGS"
                  checked={accountType === 'SAVINGS'}
                  onChange={e => setAccountType(e.target.value)}
                />

                <div>
                  <strong>Savings Account</strong>
                  <small>For personal savings and daily banking.</small>
                </div>
              </label>

              <label className={
                `account-option ${
                  accountType === 'CURRENT' ? 'selected' : ''
                }`
              }>
                <input
                  type="radio"
                  name="accountType"
                  value="CURRENT"
                  checked={accountType === 'CURRENT'}
                  onChange={e => setAccountType(e.target.value)}
                />

                <div>
                  <strong>Current Account</strong>
                  <small>For frequent banking transactions.</small>
                </div>
              </label>

              <div className="info-banner">
                Initial balance: INR 0.00.
                This is a simulated bank account.
              </div>

              <button
                className="primary-button"
                disabled={creating}
              >
                {creating
                  ? 'Creating account...'
                  : 'Create Bank Account'}
              </button>

            </form>
          </div>
        </div>
      )}

    </section>
  )
}
