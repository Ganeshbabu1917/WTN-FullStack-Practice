import api from './api'

export const moneyApi = {
  deposit: (accountNumber, data) =>
    api.post(`/accounts/${accountNumber}/deposit`, data),

  withdraw: (accountNumber, data) =>
    api.post(`/accounts/${accountNumber}/withdraw`, data),

  transfer: data =>
    api.post('/transfers', data)
}
