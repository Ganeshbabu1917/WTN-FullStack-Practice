import api from './api'

export const beneficiaryApi = {
  getAll: () =>
    api.get('/beneficiaries'),

  getById: id =>
    api.get(`/beneficiaries/${id}`),

  create: data =>
    api.post('/beneficiaries', data),

  update: (id, data) =>
    api.put(`/beneficiaries/${id}`, data),

  remove: id =>
    api.delete(`/beneficiaries/${id}`)
}
