import api from './api'

export const adminApi = {
  customers: () => api.get('/customers/admin/all'),
  accounts: () => api.get('/accounts/admin/all'),
  transactions: () => api.get('/transactions/admin/all'),
  transfers: () => api.get('/transfers/admin/all'),
  notifications: () => api.get('/notifications/admin/all'),

  updateCustomer: (id, status) =>
    api.patch('/customers/admin/' + id + '/status', null, {
      params: { status }
    }),

  updateAccount: (number, status) =>
    api.patch('/accounts/admin/' + number + '/status', null, {
      params: { status }
    })
}
