import { useEffect, useState } from 'react'
import {
  History, Download, RefreshCw, Search,
  ArrowDownLeft, ArrowUpRight, X, Copy
} from 'lucide-react'
import toast from 'react-hot-toast'

import { transactionApi } from '../../api/transactionApi'
import { formatMoney, formatDateTime } from '../../utils/formatters'

function csvCell(value) {
  let text = String(value ?? '')

  if (/^[\s]*[=+\-@]/.test(text) || /^[\t\r\n]/.test(text)) {
    text = "'" + text
  }

  return '"' + text.replace(/"/g, '""') + '"'
}

export default function TransactionsPage() {
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(false)
  const [search, setSearch] = useState('')
  const [type, setType] = useState('ALL')
  const [entry, setEntry] = useState('ALL')
  const [account, setAccount] = useState('ALL')
  const [start, setStart] = useState('')
  const [end, setEnd] = useState('')
  const [page, setPage] = useState(1)
  const [selected, setSelected] = useState(null)

  const pageSize = 10

  async function load() {
    setLoading(true)
    setError(false)

    try {
      const { data } = await transactionApi.getTransactions()
      setItems(data)
    } catch {
      setError(true)
      toast.error('Unable to load transaction history')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  useEffect(() => {
    setPage(1)
  }, [search, type, entry, account, start, end])

  const accounts = [...new Set(
    items.map(item => item.accountNumber)
  )]

  const invalidDates = Boolean(start && end && start > end)

  const filtered = invalidDates ? [] : items.filter(item => {
    const date = String(item.transactionDate || '').slice(0, 10)

    const matchesSearch = [
      item.reference,
      item.accountNumber,
      item.counterpartyAccountNumber,
      item.description,
      item.transactionType
    ].some(value =>
      String(value || '').toLowerCase()
        .includes(search.toLowerCase())
    )

    return matchesSearch &&
      (type === 'ALL' || item.transactionType === type) &&
      (entry === 'ALL' || item.entryType === entry) &&
      (account === 'ALL' || item.accountNumber === account) &&
      (!start || date >= start) &&
      (!end || date <= end)
  })

  const pageCount = Math.max(1, Math.ceil(filtered.length / pageSize))
  const currentPage = Math.min(page, pageCount)

  const visible = filtered.slice(
    (currentPage - 1) * pageSize,
    currentPage * pageSize
  )

  function resetFilters() {
    setSearch('')
    setType('ALL')
    setEntry('ALL')
    setAccount('ALL')
    setStart('')
    setEnd('')
    setPage(1)
  }

  function exportCsv() {
    const headings = [
      'Reference', 'Account Number', 'Counterparty',
      'Transaction Type', 'Entry Type', 'Amount',
      'Balance Before', 'Balance After', 'Currency',
      'Status', 'Description', 'Date'
    ]

    const rows = filtered.map(item => [
      item.reference,
      item.accountNumber,
      item.counterpartyAccountNumber,
      item.transactionType,
      item.entryType,
      item.amount,
      item.balanceBefore,
      item.balanceAfter,
      item.currency,
      item.status,
      item.description,
      item.transactionDate
    ])

    const csv = [headings, ...rows]
      .map(row => row.map(csvCell).join(','))
      .join('\r\n')

    const blob = new Blob(['\uFEFF', csv], {
      type: 'text/csv;charset=utf-8;'
    })

    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')

    link.href = url
    link.download = 'banking-transactions.csv'
    document.body.appendChild(link)
    link.click()
    link.remove()

    setTimeout(() => URL.revokeObjectURL(url), 1000)

    toast.success('Transaction history exported')
  }

  async function copyReference(reference) {
    try {
      await navigator.clipboard.writeText(reference)
      toast.success('Reference copied')
    } catch {
      toast.error('Unable to copy reference')
    }
  }

  return (
    <section>
      <div className="page-heading heading-actions">
        <div>
          <h1>Transaction History</h1>
          <p>View and filter your completed banking transactions.</p>
        </div>

        <button className="primary-button compact-button"
          onClick={exportCsv}
          disabled={loading || error || filtered.length === 0}>
          <Download size={18} />
          Export CSV
        </button>
      </div>

      <div className="panel">
        <div className="management-toolbar">
          <div className="search-field">
            <Search size={19} />
            <input aria-label="Search transactions"
              placeholder="Search reference or account..."
              value={search}
              onChange={e => setSearch(e.target.value)} />
          </div>

          <button className="secondary-button"
            onClick={load} disabled={loading}>
            <RefreshCw size={16} />
            Refresh
          </button>
        </div>

        <div className="transaction-filters">
          <div className="field">
            <label htmlFor="transactionType">Transaction Type</label>
            <select id="transactionType" value={type}
              onChange={e => setType(e.target.value)}>
              <option value="ALL">All Types</option>
              <option value="DEPOSIT">Deposit</option>
              <option value="WITHDRAWAL">Withdrawal</option>
              <option value="TRANSFER">Transfer</option>
            </select>
          </div>

          <div className="field">
            <label htmlFor="entryType">Entry Type</label>
            <select id="entryType" value={entry}
              onChange={e => setEntry(e.target.value)}>
              <option value="ALL">All Entries</option>
              <option value="CREDIT">Credit</option>
              <option value="DEBIT">Debit</option>
            </select>
          </div>

          <div className="field">
            <label htmlFor="filterAccount">Account</label>
            <select id="filterAccount" value={account}
              onChange={e => setAccount(e.target.value)}>
              <option value="ALL">All Accounts</option>
              {accounts.map(number => (
                <option key={number} value={number}>{number}</option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="startDate">From Date</label>
            <input id="startDate" type="date" value={start}
              onChange={e => setStart(e.target.value)} />
          </div>

          <div className="field">
            <label htmlFor="endDate">To Date</label>
            <input id="endDate" type="date" value={end}
              onChange={e => setEnd(e.target.value)} />
          </div>
        </div>

        {invalidDates && (
          <p className="debit-amount">
            From Date must be before or equal to To Date.
          </p>
        )}

        <button className="secondary-button" onClick={resetFilters}>
          Clear Filters
        </button>
      </div>

      <div className="panel transaction-table-panel">
        {loading ? (
          <p>Loading transactions...</p>
        ) : error ? (
          <p>Unable to load transactions. Please refresh.</p>
        ) : filtered.length === 0 ? (
          <div className="empty-state">
            <History size={45} />
            <h2>No transactions found</h2>
            <p>Completed transactions will appear here.</p>
          </div>
        ) : (
          <>
            <div className="heading-actions">
              <h3>{filtered.length} Transactions</h3>
            </div>

            <div className="table-scroll">
              <table className="bank-table">
                <thead>
                  <tr>
                    <th>Transaction</th>
                    <th>Account</th>
                    <th>Date</th>
                    <th>Amount</th>
                    <th>Balance After</th>
                    <th>Status</th>
                    <th>Details</th>
                  </tr>
                </thead>

                <tbody>
                  {visible.map(item => (
                    <tr key={item.id}>
                      <td>
                        <div className="transaction-type-cell">
                          <div className={
                            item.entryType === 'CREDIT'
                              ? 'entry-icon credit-icon'
                              : 'entry-icon debit-icon'
                          }>
                            {item.entryType === 'CREDIT'
                              ? <ArrowDownLeft size={19} />
                              : <ArrowUpRight size={19} />}
                          </div>

                          <div>
                            <strong>{item.transactionType}</strong>
                            <small>{item.entryType}</small>
                          </div>
                        </div>
                      </td>

                      <td>{item.accountNumber}</td>
                      <td>{formatDateTime(item.transactionDate)}</td>

                      <td className={
                        item.entryType === 'CREDIT'
                          ? 'credit-amount'
                          : 'debit-amount'
                      }>
                        {item.entryType === 'CREDIT' ? '+' : '-'}
                        {formatMoney(item.amount)}
                      </td>

                      <td>{formatMoney(item.balanceAfter)}</td>

                      <td>
                        <span className="success-status">{item.status}</span>
                      </td>

                      <td>
                        <button className="secondary-button"
                          onClick={() => setSelected(item)}>
                          View
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="pagination-bar">
              <button className="secondary-button"
                disabled={currentPage === 1}
                onClick={() => setPage(currentPage - 1)}>
                Previous
              </button>

              <span>Page {currentPage} of {pageCount}</span>

              <button className="secondary-button"
                disabled={currentPage === pageCount}
                onClick={() => setPage(currentPage + 1)}>
                Next
              </button>
            </div>
          </>
        )}
      </div>

      {selected && (
        <div className="modal-overlay">
          <div className="bank-modal" role="dialog" aria-modal="true"
            aria-labelledby="transaction-details-title">

            <div className="modal-heading">
              <h2 id="transaction-details-title">Transaction Details</h2>

              <button className="icon-button" aria-label="Close"
                onClick={() => setSelected(null)}>
                <X size={22} />
              </button>
            </div>

            <div className="confirmation-amount">
              {formatMoney(selected.amount)}
            </div>

            <div className="receipt-details">
              {[
                ['Reference', selected.reference],
                ['Account', selected.accountNumber],
                ['Counterparty', selected.counterpartyAccountNumber],
                ['Type', selected.transactionType],
                ['Entry', selected.entryType],
                ['Previous Balance', formatMoney(selected.balanceBefore)],
                ['Updated Balance', formatMoney(selected.balanceAfter)],
                ['Description', selected.description],
                ['Date', formatDateTime(selected.transactionDate)],
                ['Status', selected.status]
              ].map(([label, value]) => (
                <div className="receipt-row" key={label}>
                  <span>{label}</span>
                  <strong>{value || '-'}</strong>
                </div>
              ))}
            </div>

            <button className="secondary-button"
              onClick={() => copyReference(selected.reference)}>
              <Copy size={16} />
              Copy Reference
            </button>
          </div>
        </div>
      )}
    </section>
  )
}
