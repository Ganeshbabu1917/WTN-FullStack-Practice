export function formatMoney(amount) {
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    minimumFractionDigits: 2
  }).format(Number(amount ?? 0))
}

export function formatDate(value) {
  if (!value) return '-'

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) return '-'

  return date.toLocaleDateString('en-IN', {
    day: '2-digit',
    month: 'short',
    year: 'numeric'
  })
}

export function formatDateTime(value) {
  if (!value) return '-'

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) return '-'

  return date.toLocaleString('en-IN', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

export function maskAccount(number) {
  return `XXXX XXXX XXXX ${String(number).slice(-4)}`
}

export function totalBalance(accounts) {
  const paise = accounts.reduce((total, account) => {
    const value = String(account.balance ?? '0')
    const [whole, fraction = ''] = value.split('.')

    return total +
      BigInt(whole) * 100n +
      BigInt(fraction.padEnd(2, '0').slice(0, 2))
  }, 0n)

  return Number(paise) / 100
}
