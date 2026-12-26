import api from './api'

export const accountApi = {
  getAccounts: () =>
    api.get('/accounts/me'),

  createAccount: accountType =>
    api.post('/accounts', { accountType }),

  getAccount: accountNumber =>
    api.get(`/accounts/${accountNumber}`),

  getBalance: accountNumber =>
    api.get(`/accounts/${accountNumber}/balance`)
}
