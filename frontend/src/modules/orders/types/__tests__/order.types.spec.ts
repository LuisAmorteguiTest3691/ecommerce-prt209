import { describe, expect, it } from 'vitest'

import { ORDER_STATUS_IDS, ORDER_STATUS_OPTIONS, OrderStatus } from '../order.types'

describe('estados de pedido', () => {
  it('usa los mismos identificadores que la base de datos', () => {
    expect(ORDER_STATUS_IDS).toEqual({ PENDING: 1, PAID: 2, CANCELLED: 3 })
  })

  it('ofrece una opción con etiqueta y color por cada estado', () => {
    expect(ORDER_STATUS_OPTIONS).toEqual([
      { value: OrderStatus.Pending, label: 'Pendiente', severity: 'warn' },
      { value: OrderStatus.Paid, label: 'Pagado', severity: 'success' },
      { value: OrderStatus.Cancelled, label: 'Cancelado', severity: 'secondary' },
    ])
  })
})
