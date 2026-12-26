import api from './api'

export const customerApi = {
  getProfile: () => api.get('/customers/me'),

  createProfile: data =>
    api.post('/customers', data),

  updateProfile: data =>
    api.put('/customers/me', data)
}
