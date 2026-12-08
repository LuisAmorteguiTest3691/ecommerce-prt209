import { describe, expect, it } from 'vitest'

import { periodStatus, type DiscountPeriod } from '../discount-period.types'

const december: DiscountPeriod = {
  id: 1,
  name: 'Diciembre con descuentos',
  startAt: '2026-12-01T00:00:00Z',
  endAt: '2026-12-24T23:59:00Z',
  active: true,
}

describe('periodStatus', () => {
  it('es vigente entre la fecha inicial y la final', () => {
    expect(periodStatus(december, new Date('2026-12-08T12:00:00Z'))).toBe('current')
  })

  it('está programado antes de la fecha inicial', () => {
    expect(periodStatus(december, new Date('2026-11-30T23:59:00Z'))).toBe('scheduled')
  })

  it('está finalizado desde la fecha final', () => {
    expect(periodStatus(december, new Date('2026-12-24T23:59:00Z'))).toBe('finished')
  })

  it('está inactivo si fue desactivado, sin importar las fechas', () => {
    const inactive = { ...december, active: false }

    expect(periodStatus(inactive, new Date('2026-12-08T12:00:00Z'))).toBe('inactive')
  })
})
