const currencyFormatter = new Intl.NumberFormat('es-CO', {
  style: 'currency',
  currency: 'COP',
  minimumFractionDigits: 0,
  maximumFractionDigits: 2,
})

export function formatCurrency(value: number | null | undefined): string {
  return value === null || value === undefined ? '' : currencyFormatter.format(value)
}

const dateTimeFormatter = new Intl.DateTimeFormat('es-CO', {
  dateStyle: 'medium',
  timeStyle: 'short',
})

export function formatDateTime(utcValue: string | null | undefined): string {
  if (!utcValue) {
    return ''
  }
  const hasZone = /([zZ]|[+-]\d{2}:\d{2})$/.test(utcValue)
  return dateTimeFormatter.format(new Date(hasZone ? utcValue : `${utcValue}Z`))
}
