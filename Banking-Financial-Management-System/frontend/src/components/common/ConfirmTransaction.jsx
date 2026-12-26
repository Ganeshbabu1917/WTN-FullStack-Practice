import { X, ShieldCheck } from 'lucide-react'
import { formatMoney } from '../../utils/formatters'

export default function ConfirmTransaction({
  operation,
  account,
  beneficiary,
  amount,
  description,
  submitting,
  onConfirm,
  onCancel
}) {

  return (
    <div className="modal-overlay">

      <div
        className="bank-modal"
        role="dialog"
        aria-modal="true"
        aria-labelledby="confirm-title"
      >

        <div className="modal-heading">

          <h2 id="confirm-title">
            Confirm {operation}
          </h2>

          <button
            className="icon-button"
            onClick={onCancel}
            disabled={submitting}
            aria-label="Close confirmation"
          >
            <X size={22} />
          </button>

        </div>

        <p>Please review your transaction details.</p>

        <div className="confirmation-amount">
          {formatMoney(amount)}
        </div>

        <div className="receipt-details">

          <div className="receipt-row">
            <span>Account</span>
            <strong>{account.accountNumber}</strong>
          </div>

          {beneficiary && (
            <>
              <div className="receipt-row">
                <span>Beneficiary</span>
                <strong>{beneficiary.beneficiaryName}</strong>
              </div>

              <div className="receipt-row">
                <span>Receiver Account</span>
                <strong>{beneficiary.accountNumber}</strong>
              </div>
            </>
          )}

          <div className="receipt-row">
            <span>Amount</span>
            <strong>{formatMoney(amount)}</strong>
          </div>

          <div className="receipt-row">
            <span>Remarks</span>
            <strong>{description || '-'}</strong>
          </div>

        </div>

        <div className="info-banner">
          <ShieldCheck size={21} />
          This transaction uses simulated money only.
        </div>

        <button
          className="primary-button"
          disabled={submitting}
          onClick={onConfirm}
        >
          {submitting
            ? 'Processing...'
            : `Confirm ${operation}`}
        </button>

        <button
          className="secondary-button cancel-button"
          disabled={submitting}
          onClick={onCancel}
        >
          Cancel
        </button>

      </div>
    </div>
  )
}
