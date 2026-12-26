import {
  useEffect,
  useState,
  useRef
} from 'react'

import {
  Link,
  useSearchParams
} from 'react-router-dom'

import {
  Wallet,
  ArrowDownToLine,
  ArrowUpFromLine,
  ArrowLeftRight,
  AlertCircle,
  ShieldCheck
} from 'lucide-react'

import toast from 'react-hot-toast'

import { accountApi } from '../../api/accountApi'
import { moneyApi } from '../../api/moneyApi'
import { beneficiaryApi } from '../../api/beneficiaryApi'
import { useAuth } from '../../context/AuthContext'

import TransactionReceipt from '../../components/common/TransactionReceipt'
import ConfirmTransaction from '../../components/common/ConfirmTransaction'

import {
  formatMoney
} from '../../utils/formatters'

const settings = {
  deposit: {
    title: 'Deposit Money',
    operation: 'Deposit',
    description: 'Add simulated money to your bank account.',
    icon: ArrowDownToLine
  },

  withdraw: {
    title: 'Withdraw Money',
    operation: 'Withdrawal',
    description: 'Withdraw simulated money from your bank account.',
    icon: ArrowUpFromLine
  },

  transfer: {
    title: 'Fund Transfer',
    operation: 'Fund Transfer',
    description: 'Transfer simulated money to a saved beneficiary.',
    icon: ArrowLeftRight
  }
}

function toPaise(value) {
  const [whole, fraction = ''] = String(value).split('.')

  return BigInt(whole) * 100n +
    BigInt(fraction.padEnd(2, '0').slice(0, 2))
}

export default function MoneyPage({ mode }) {

  const config = settings[mode]
  const OperationIcon = config.icon
  const isTransfer = mode === 'transfer'

  const { user } = useAuth()
  const [searchParams] = useSearchParams()

  const requestedAccount =
    searchParams.get('account') || ''

  const pendingKey =
    `banking_pending_transfer_${user?.userId}`

  const [accounts, setAccounts] = useState([])
  const [beneficiaries, setBeneficiaries] = useState([])

  const [accountNumber, setAccountNumber] = useState('')
  const [beneficiaryId, setBeneficiaryId] = useState('')
  const [amount, setAmount] = useState('')
  const [description, setDescription] = useState('')

  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [confirmation, setConfirmation] = useState(false)
  const [receipt, setReceipt] = useState(null)
  const [uncertain, setUncertain] = useState(false)

  const requestLock = useRef(false)

  const [pendingTransfer, setPendingTransfer] = useState(() => {
    if (!isTransfer) return null

    try {
      return JSON.parse(
        sessionStorage.getItem(pendingKey) || 'null'
      )
    } catch {
      return null
    }
  })

  const selectedAccount = accounts.find(
    account => account.accountNumber === accountNumber
  )

  const selectedBeneficiary = beneficiaries.find(
    beneficiary => String(beneficiary.id) === beneficiaryId
  )

  async function loadData() {
    setLoading(true)
    setLoadError(false)

    try {
      const { data } = await accountApi.getAccounts()

      const activeAccounts = data.filter(
        account => account.status === 'ACTIVE'
      )

      setAccounts(activeAccounts)

      const initialAccount = activeAccounts.find(
        account => account.accountNumber === requestedAccount
      )

      setAccountNumber(
        initialAccount?.accountNumber ||
        activeAccounts[0]?.accountNumber ||
        ''
      )

      if (isTransfer) {
        const response = await beneficiaryApi.getAll()

        setBeneficiaries(response.data)
      }

    } catch {
      setLoadError(true)
      toast.error('Unable to load banking information')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadData()
  }, [])

  function clearPendingTransfer() {
    sessionStorage.removeItem(pendingKey)
    setPendingTransfer(null)
  }

  function validate(event) {
    event.preventDefault()

    if (!selectedAccount) {
      toast.error('Select an active bank account')
      return
    }

    if (!/^\d{1,12}(\.\d{1,2})?$/.test(amount) ||
        toPaise(amount) <= 0n) {
      toast.error('Enter a positive amount with up to 2 decimal places')
      return
    }

    if (mode !== 'deposit' &&
        toPaise(amount) > toPaise(selectedAccount.balance)) {
      toast.error('Insufficient account balance')
      return
    }

    if (isTransfer && !selectedBeneficiary) {
      toast.error('Select a beneficiary')
      return
    }

    if (isTransfer &&
        selectedBeneficiary.accountNumber === accountNumber) {
      toast.error('Sender and receiver accounts must be different')
      return
    }

    setConfirmation(true)
  }

  async function executeTransaction(retryPayload = null) {

    if (requestLock.current) return

    requestLock.current = true
    setSubmitting(true)

    let payload = retryPayload

    try {
      let response

      if (isTransfer) {

        if (!payload) {
          payload = {
            senderAccountNumber: accountNumber,
            beneficiaryId: Number(beneficiaryId),
            amount: amount,
            remarks: description.trim(),
            idempotencyKey: crypto.randomUUID()
          }
        }

        sessionStorage.setItem(
          pendingKey,
          JSON.stringify(payload)
        )

        setPendingTransfer(payload)

        response = await moneyApi.transfer(payload)

      } else {

        const moneyRequest = {
          amount: amount,
          description: description.trim()
        }

        response = mode === 'deposit'
          ? await moneyApi.deposit(accountNumber, moneyRequest)
          : await moneyApi.withdraw(accountNumber, moneyRequest)
      }

      if (response.data.status !== 'SUCCESS') {
        throw new Error('Transaction outcome not confirmed')
      }

      setReceipt(response.data)
      setConfirmation(false)
      setUncertain(false)

      if (isTransfer) {
        clearPendingTransfer()
      }

      toast.success(`${config.operation} successful`)

    } catch (error) {

      const status = error.response?.status

      const uncertainOutcome =
        !status || status >= 500 || status === 408

      setConfirmation(false)

      if (uncertainOutcome) {

        setUncertain(true)

        toast.error(
          'Transaction outcome is uncertain. Check your account before submitting again.'
        )

      } else {

        if (isTransfer && !retryPayload &&
            [400, 403, 404, 422].includes(status)) {
          clearPendingTransfer()
        }

        toast.error(
          error.response?.data?.message ||
          error.response?.data?.detail ||
          'Transaction could not be completed'
        )

        await loadData()
      }

    } finally {
      setSubmitting(false)
      requestLock.current = false
    }
  }

  function resetTransaction() {
    setReceipt(null)
    setAmount('')
    setDescription('')
    setBeneficiaryId('')
    setUncertain(false)
    loadData()
  }

  if (receipt) {
    return (
      <TransactionReceipt
        receipt={receipt}
        operation={config.operation}
        onNewTransaction={resetTransaction}
      />
    )
  }

  return (
    <section>

      <div className="page-heading">
        <h1>{config.title}</h1>
        <p>{config.description}</p>
      </div>

      {loading ? (
        <div className="panel">Loading accounts...</div>

      ) : loadError ? (
        <div className="panel">
          <h3>Unable to load banking information</h3>
          <button
            className="secondary-button"
            onClick={loadData}
          >
            Retry
          </button>
        </div>

      ) : pendingTransfer && isTransfer ? (

        <div className="panel money-form-panel">

          <div className="info-banner">
            <AlertCircle size={23} />
            A previous transfer requires confirmation.
          </div>

          <h2>Pending Transfer</h2>

          <div className="receipt-details">

            <div className="receipt-row">
              <span>Sender Account</span>
              <strong>{pendingTransfer.senderAccountNumber}</strong>
            </div>

            <div className="receipt-row">
              <span>Beneficiary ID</span>
              <strong>{pendingTransfer.beneficiaryId}</strong>
            </div>

            <div className="receipt-row">
              <span>Amount</span>
              <strong>{formatMoney(pendingTransfer.amount)}</strong>
            </div>

            <div className="receipt-row">
              <span>Request Key</span>
              <strong>{pendingTransfer.idempotencyKey}</strong>
            </div>

          </div>

          <p>
            Retry using the same request key to avoid
            creating a second transfer.
          </p>

          <button
            className="primary-button"
            disabled={submitting}
            onClick={() => executeTransaction(pendingTransfer)}
          >
            {submitting ? 'Checking...' : 'Retry Same Transfer'}
          </button>

          <Link
            className="secondary-button cancel-button"
            to="/customer/accounts"
          >
            Check Account Balances
          </Link>

        </div>

      ) : uncertain ? (

        <div className="panel money-form-panel">
          <div className="info-banner">
            <AlertCircle size={23} />
            The transaction outcome could not be confirmed.
          </div>

          <h2>Check your account</h2>

          <p>
            Do not submit another deposit or withdrawal
            until you have checked the account balance
            and transaction history.
          </p>

          <Link
            className="secondary-button"
            to="/customer/accounts"
          >
            View My Accounts
          </Link>
        </div>

      ) : accounts.length === 0 ? (

        <div className="panel empty-state">
          <Wallet size={45} />
          <h2>No active bank accounts</h2>
          <p>Open a bank account before performing transactions.</p>

          <Link
            className="primary-button compact-button"
            to="/customer/accounts"
          >
            Open Bank Account
          </Link>
        </div>

      ) : (

        <div className="money-layout">

          <div className="panel money-form-panel">

            <div className="money-form-heading">

              <div className="action-icon">
                <OperationIcon size={26} />
              </div>

              <div>
                <h2>{config.title}</h2>
                <p>Enter your transaction details.</p>
              </div>

            </div>

            <form onSubmit={validate}>

              <div className="field money-field">
                <label htmlFor="account">
                  {isTransfer ? 'From Account' : 'Select Account'}
                </label>

                <select
                  id="account"
                  value={accountNumber}
                  onChange={e => setAccountNumber(e.target.value)}
                  required
                >
                  <option value="">Select account</option>

                  {accounts.map(account => (
                    <option
                      key={account.id}
                      value={account.accountNumber}
                    >
                      {account.accountType} - {account.accountNumber}
                    </option>
                  ))}
                </select>
              </div>

              {selectedAccount && (
                <div className="available-balance">
                  <span>Available Balance</span>
                  <strong>
                    {formatMoney(selectedAccount.balance)}
                  </strong>
                </div>
              )}

              {isTransfer && (
                <div className="field money-field">

                  <label htmlFor="beneficiary">
                    Select Beneficiary
                  </label>

                  <select
                    id="beneficiary"
                    value={beneficiaryId}
                    onChange={e => setBeneficiaryId(e.target.value)}
                    required
                  >
                    <option value="">Choose beneficiary</option>

                    {beneficiaries.map(beneficiary => (
                      <option
                        key={beneficiary.id}
                        value={beneficiary.id}
                        disabled={
                          beneficiary.accountNumber === accountNumber
                        }
                      >
                        {beneficiary.beneficiaryName} - {beneficiary.accountNumber}
                      </option>
                    ))}
                  </select>

                  {beneficiaries.length === 0 && (
                    <p className="field-help">
                      No beneficiaries available.
                      Add a recipient from the Beneficiaries page.
                    </p>
                  )}

                </div>
              )}

              {selectedBeneficiary && isTransfer && (
                <div className="beneficiary-preview">
                  <strong>
                    {selectedBeneficiary.beneficiaryName}
                  </strong>
                  <span>
                    {selectedBeneficiary.accountNumber}
                  </span>
                  <small>
                    IFSC: {selectedBeneficiary.ifscCode}
                  </small>
                </div>
              )}

              <div className="field money-field">

                <label htmlFor="amount">Amount (INR)</label>

                <div className="amount-input">
                  <span>INR</span>

                  <input
                    id="amount"
                    type="text"
                    inputMode="decimal"
                    placeholder="0.00"
                    value={amount}
                    onChange={e => setAmount(e.target.value)}
                    maxLength={15}
                    required
                  />
                </div>

                <div className="quick-amounts">
                  {[500, 1000, 2000, 5000].map(value => (
                    <button
                      key={value}
                      type="button"
                      className={
                        `secondary-button ${
                          amount === String(value)
                            ? 'selected-amount'
                            : ''
                        }`
                      }
                      onClick={() => setAmount(String(value))}
                    >
                      {formatMoney(value)}
                    </button>
                  ))}
                </div>

              </div>

              <div className="field money-field">

                <label htmlFor="description">
                  {isTransfer ? 'Remarks' : 'Description'} (Optional)
                </label>

                <textarea
                  id="description"
                  rows={3}
                  maxLength={255}
                  value={description}
                  onChange={e => setDescription(e.target.value)}
                  placeholder="Enter transaction remarks"
                />

              </div>

              <button
                className="primary-button"
                disabled={
                  submitting ||
                  (isTransfer && beneficiaries.length === 0)
                }
              >
                Continue to {config.operation}
              </button>

            </form>
          </div>

          <aside className="panel money-info-panel">

            <div className="action-icon">
              <ShieldCheck size={25} />
            </div>

            <h3>Transaction Information</h3>

            <div className="transaction-tip">
              <strong>Verify account details</strong>
              <p>
                Review the selected account and amount
                before confirming.
              </p>
            </div>

            <div className="transaction-tip">
              <strong>Transaction reference</strong>
              <p>
                Successful transactions generate a
                unique reference number.
              </p>
            </div>

            <div className="transaction-tip">
              <strong>Transaction history</strong>
              <p>
                Completed transactions are recorded
                through our banking services.
              </p>
            </div>

            <div className="transaction-tip">
              <strong>Simulated money only</strong>
              <p>
                No real financial transactions take place.
              </p>
            </div>

          </aside>

        </div>
      )}

      {confirmation && selectedAccount && (
        <ConfirmTransaction
          operation={config.operation}
          account={selectedAccount}
          beneficiary={isTransfer ? selectedBeneficiary : null}
          amount={amount}
          description={description}
          submitting={submitting}
          onConfirm={() => executeTransaction()}
          onCancel={() => setConfirmation(false)}
        />
      )}

    </section>
  )
}

