import { describe, expect, it } from 'vitest'

import { formatCurrency, formatDateTime } from '../format'

function normalizeSpaces(value: string): string {
  return value.replace(/\s/g, ' ')
}

describe('formatCurrency', () => {
  it('formatea pesos colombianos con separador de miles y sin decimales', () => {
    expect(normalizeSpaces(formatCurrency(129900))).toBe('$ 129.900')
  })

  it('conserva los decimales cuando existen', () => {
    expect(normalizeSpaces(formatCurrency(1500.5))).toBe('$ 1.500,5')
  })

  it('devuelve texto vacío para valores nulos o indefinidos', () => {
    expect(formatCurrency(null)).toBe('')
    expect(formatCurrency(undefined)).toBe('')
  })
})

describe('formatDateTime', () => {
  it('interpreta como UTC una fecha que llega sin zona horaria', () => {
    expect(formatDateTime('2026-12-08T15:30:00')).toBe(formatDateTime('2026-12-08T15:30:00Z'))
  })

  it('respeta la zona horaria cuando la fecha ya la trae', () => {
    expect(formatDateTime('2026-12-08T10:30:00-05:00')).toBe(formatDateTime('2026-12-08T15:30:00Z'))
  })

  it('devuelve texto vacío cuando no hay fecha', () => {
    expect(formatDateTime(null)).toBe('')
    expect(formatDateTime('')).toBe('')
  })
})
