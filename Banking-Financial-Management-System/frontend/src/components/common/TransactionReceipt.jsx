import {
  CheckCircle2,
  Copy,
  ArrowLeft,
  Printer
} from 'lucide-react'

import { Link } from 'react-router-dom'
import toast from 'react-hot-toast'

import {
  formatMoney,
  formatDateTime
} from '../../utils/formatters'

export default function TransactionReceipt({
  receipt,
  operation,
  onNewTransaction
}) {

  async function copyReference() {
    try {
      await navigator.clipboard.writeText(
        receipt.transactionReference
      )

      toast.success('Transaction reference copied')
    } catch {
      toast.error('Unable to copy reference')
    }
  }

  return (
    <div className="panel receipt-panel">

      <div className="receipt-success-icon">
        <CheckCircle2 size={45} />
      </div>

      <h1>{operation} Successful</h1>

      <p>Your simulated transaction has been completed.</p>

      <div className="receipt-amount">
        {formatMoney(receipt.amount)}
      </div>

      <div className="receipt-details">

        <div className="receipt-row">
          <span>Transaction Reference</span>
          <div className="reference-value">
            <strong>{receipt.transactionReference}</strong>

            <button
              className="icon-button"
              onClick={copyReference}
              aria-label="Copy reference"
            >
              <Copy size={16} />
            </button>
          </div>
        </div>

        {receipt.accountNumber && (
          <div className="receipt-row">
            <span>Account Number</span>
            <strong>{receipt.accountNumber}</strong>
          </div>
        )}

        {receipt.senderAccountNumber && (
          <div className="receipt-row">
            <span>Sender Account</span>
            <strong>{receipt.senderAccountNumber}</strong>
          </div>
        )}

        {receipt.receiverAccountNumber && (
          <div className="receipt-row">
            <span>Receiver Account</span>
            <strong>{receipt.receiverAccountNumber}</strong>
          </div>
        )}

        {receipt.balanceBefore != null && (
          <div className="receipt-row">
            <span>Previous Balance</span>
            <strong>
              {formatMoney(receipt.balanceBefore)}
            </strong>
          </div>
        )}

        {receipt.balanceAfter != null && (
          <div className="receipt-row">
            <span>Balance After Transaction</span>
            <strong>
              {formatMoney(receipt.balanceAfter)}
            </strong>
          </div>
        )}

        {receipt.senderBalance != null && (
          <div className="receipt-row">
            <span>Sender Balance After Transfer</span>
            <strong>
              {formatMoney(receipt.senderBalance)}
            </strong>
          </div>
        )}

        {receipt.transactionDate && (
          <div className="receipt-row">
            <span>Transaction Date</span>
            <strong>
              {formatDateTime(receipt.transactionDate)}
            </strong>
          </div>
        )}

        <div className="receipt-row">
          <span>Status</span>
          <span className="success-status">
            {receipt.status}
          </span>
        </div>

      </div>

      <div className="receipt-actions">

        <button
          className="secondary-button"
          onClick={() => window.print()}
        >
          <Printer size={17} />
          Print Receipt
        </button>

        <button
          className="secondary-button"
          onClick={onNewTransaction}
        >
          New Transaction
        </button>

        <Link
          className="primary-button compact-button"
          to="/customer/accounts"
        >
          <ArrowLeft size={17} />
          My Accounts
        </Link>

      </div>

      <small className="simulation-note">
        Educational simulation. No real money was transferred.
      </small>

    </div>
  )
}
