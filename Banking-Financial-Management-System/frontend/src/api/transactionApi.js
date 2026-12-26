import api from './api'

export const transactionApi = {
  getTransactions: () =>
    api.get('/transactions/me'),

  getByAccount: accountNumber =>
    api.get(`/transactions/account/${accountNumber}`),

  getByReference: reference =>
    api.get(`/transactions/reference/${reference}`),

  getByType: type =>
    api.get(`/transactions/type/${type}`),

  getByDate: (start, end) =>
    api.get('/transactions/date', {
      params: { start, end }
    })
}
