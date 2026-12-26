import api from './api'

export const notificationApi = {
  getNotifications: () =>
    api.get('/notifications/me'),

  getUnreadCount: () =>
    api.get('/notifications/unread-count'),

  markAsRead: id =>
    api.patch(`/notifications/${id}/read`),

  markAllAsRead: () =>
    api.patch('/notifications/read-all')
}
