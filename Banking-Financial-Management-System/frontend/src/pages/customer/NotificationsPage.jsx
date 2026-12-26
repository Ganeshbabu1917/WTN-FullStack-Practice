import { useEffect, useState, useRef } from 'react'
import {
  Bell, Check, CheckCheck, RefreshCw,
  ArrowDownToLine, ArrowUpFromLine,
  ArrowLeftRight, Landmark
} from 'lucide-react'
import toast from 'react-hot-toast'

import { notificationApi } from '../../api/notificationApi'
import { formatDateTime } from '../../utils/formatters'

const notificationIcons = {
  DEPOSIT: ArrowDownToLine,
  WITHDRAWAL: ArrowUpFromLine,
  TRANSFER_SENT: ArrowLeftRight,
  TRANSFER_RECEIVED: ArrowLeftRight,
  ACCOUNT_CREATED: Landmark
}

export default function NotificationsPage() {
  const [items, setItems] = useState([])
  const [unreadCount, setUnreadCount] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(false)
  const [filter, setFilter] = useState('ALL')
  const [busy, setBusy] = useState(false)
  const lock = useRef(false)

  async function load() {
    setLoading(true)
    setError(false)

    try {
      const [notifications, count] = await Promise.all([
        notificationApi.getNotifications(),
        notificationApi.getUnreadCount()
      ])

      setItems(notifications.data)
      setUnreadCount(count.data.unreadCount)

    } catch {
      setError(true)
      toast.error('Unable to load notifications')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  async function markRead(id) {
    if (lock.current) return

    lock.current = true
    setBusy(true)

    try {
      await notificationApi.markAsRead(id)
      await load()
      toast.success('Notification marked as read')
    } catch {
      toast.error('Unable to update notification')
    } finally {
      setBusy(false)
      lock.current = false
    }
  }

  async function markAllRead() {
    if (lock.current) return

    lock.current = true
    setBusy(true)

    try {
      await notificationApi.markAllAsRead()
      await load()
      toast.success('All notifications marked as read')
    } catch {
      toast.error('Unable to update notifications')
    } finally {
      setBusy(false)
      lock.current = false
    }
  }

  const filtered = items.filter(item =>
    filter === 'ALL' || item.status === filter
  )

  return (
    <section>
      <div className="page-heading heading-actions">
        <div>
          <h1>Notifications</h1>
          <p>Stay updated with your banking activity.</p>
        </div>

        <button className="primary-button compact-button"
          disabled={busy || loading || error || !unreadCount}
          onClick={markAllRead}>
          <CheckCheck size={19} />
          Mark All as Read
        </button>
      </div>

      <div className="summary-grid">
        <div className="panel summary-card">
          <div className="action-icon"><Bell size={23} /></div>
          <small>Total Notifications</small>
          <h2>{loading || error ? '-' : items.length}</h2>
        </div>

        <div className="panel summary-card">
          <div className="action-icon"><Bell size={23} /></div>
          <small>Unread Notifications</small>
          <h2>{loading || error ? '-' : unreadCount}</h2>
        </div>

        <div className="panel summary-card">
          <div className="action-icon"><CheckCheck size={23} /></div>
          <small>Read Notifications</small>
          <h2>{
            loading || error ? '-' :
            items.filter(item => item.status === 'READ').length
          }</h2>
        </div>
      </div>

      <div className="panel management-toolbar">
        <div className="notification-tabs">
          {['ALL', 'UNREAD', 'READ'].map(value => (
            <button key={value}
              className={
                'secondary-button ' +
                (filter === value ? 'selected-amount' : '')
              }
              aria-pressed={filter === value}
              onClick={() => setFilter(value)}>
              {value === 'ALL' ? 'All' :
                value === 'UNREAD' ? 'Unread' : 'Read'}
            </button>
          ))}
        </div>

        <button className="secondary-button"
          disabled={loading || busy}
          onClick={load}>
          <RefreshCw size={16} />
          Refresh
        </button>
      </div>

      {loading ? (
        <div className="panel">Loading notifications...</div>
      ) : error ? (
        <div className="panel">
          Unable to load notifications. Please refresh.
        </div>
      ) : filtered.length === 0 ? (
        <div className="panel empty-state">
          <Bell size={45} />
          <h2>No notifications found</h2>
          <p>Your banking activity updates will appear here.</p>
        </div>
      ) : (
        <div className="notification-list">
          {filtered.map(item => {
            const Icon = notificationIcons[item.notificationType] || Bell

            return (
              <article key={item.id}
                className={
                  'panel notification-item ' +
                  (item.status === 'UNREAD' ? 'notification-unread' : '')
                }>

                <div className="notification-icon">
                  <Icon size={23} />
                </div>

                <div className="notification-content">
                  <div className="notification-title">
                    <h3>{item.title}</h3>

                    {item.status === 'UNREAD' && (
                      <span className="unread-dot" aria-label="Unread" />
                    )}
                  </div>

                  <p>{item.message}</p>

                  <small>{formatDateTime(item.createdAt)}</small>
                </div>

                {item.status === 'UNREAD' ? (
                  <button className="secondary-button"
                    disabled={busy}
                    onClick={() => markRead(item.id)}>
                    <Check size={16} />
                    Mark as Read
                  </button>
                ) : (
                  <span className="notification-read">
                    <CheckCheck size={18} />
                    Read
                  </span>
                )}
              </article>
            )
          })}
        </div>
      )}
    </section>
  )
}
