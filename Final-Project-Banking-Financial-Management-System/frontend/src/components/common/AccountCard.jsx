import {
  Landmark,
  Copy,
  RefreshCw,
  ArrowDownToLine,
  ArrowUpFromLine,
  ArrowLeftRight
} from 'lucide-react'

import { Link } from 'react-router-dom'
import toast from 'react-hot-toast'

import {
  formatMoney,
  formatDate
} from '../../utils/formatters'

export default function AccountCard({
  account,
  onRefresh,
  refreshing
}) {

  async function copyNumber() {
    try {
      await navigator.clipboard.writeText(
        account.accountNumber
      )

      toast.success('Account number copied')
    } catch {
      toast.error('Unable to copy account number')
    }
  }

  return (
    <div className="bank-account-wrapper">

      <div className={
        `bank-account-card ${
          account.accountType === 'CURRENT'
            ? 'current-account'
            : ''
        }`
      }>

        <div className="bank-card-top">
          <div className="bank-card-type">
            <Landmark size={23} />
            <span>{account.accountType} ACCOUNT</span>
          </div>

          <span className="bank-card-status">
            {account.status}
          </span>
        </div>

        <div className="bank-card-balance">
          <small>Available Balance</small>
          <h2>{formatMoney(account.balance)}</h2>
        </div>

        <div className="bank-card-number">
          <div>
            <small>Account Number</small>
            <strong>{account.accountNumber}</strong>
          </div>

          <button
            type="button"
            className="card-icon-button"
            onClick={copyNumber}
            aria-label="Copy account number"
          >
            <Copy size={18} />
          </button>
        </div>

        <div className="bank-card-bottom">
          <div>
            <small>IFSC Code</small>
            <strong>{account.ifscCode}</strong>
          </div>

          <div>
            <small>Currency</small>
            <strong>{account.currency}</strong>
          </div>

          <div>
            <small>Opened On</small>
            <strong>{formatDate(account.createdAt)}</strong>
          </div>
        </div>

      </div>

      <div className="bank-card-actions">

        <button
          className="secondary-button"
          disabled={refreshing}
          onClick={() => onRefresh(account.accountNumber)}
        >
          <RefreshCw size={15} />
          Refresh
        </button>

        {account.status === 'ACTIVE' && (
          <>
            <Link
              className="secondary-button"
              to={`/customer/deposit?account=${account.accountNumber}`}
            >
              <ArrowDownToLine size={15} />
              Deposit
            </Link>

            <Link
              className="secondary-button"
              to={`/customer/withdraw?account=${account.accountNumber}`}
            >
              <ArrowUpFromLine size={15} />
              Withdraw
            </Link>

            <Link
              className="secondary-button"
              to={`/customer/transfer?account=${account.accountNumber}`}
            >
              <ArrowLeftRight size={15} />
              Transfer
            </Link>
          </>
        )}

      </div>
    </div>
  )
}
