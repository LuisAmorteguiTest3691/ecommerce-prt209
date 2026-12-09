import { describe, expect, it } from 'vitest'

import type { Product } from '@/modules/catalog/types/product.types'
import type { Order } from '@/modules/orders/types/order.types'

import {
  lowStockNotifications,
  pendingOrderNotifications,
  promotionNotifications,
} from '../notification.types'

function order(id: number, status: Order['status']): Order {
  return {
    id,
    orderNumber: `ORD-${id}`,
    customerId: 1,
    discountPeriodId: null,
    status,
    orderDate: '2026-12-08T15:00:00Z',
    randomOrder: false,
    subtotal: 1000,
    discountTotal: 0,
    total: 1000,
    items: [],
    discounts: [],
  }
}

describe('notificaciones', () => {
  it('solo genera notificaciones de pedidos pendientes', () => {
    const result = pendingOrderNotifications(
      [order(1, 'PENDING'), order(2, 'PAID'), order(3, 'CANCELLED')],
      'my-orders',
    )

    expect(result).toHaveLength(1)
    expect(result[0]).toMatchObject({
      id: 'order-1',
      kind: 'order',
      title: 'Pedido ORD-1 pendiente de pago',
      routeName: 'my-orders',
    })
  })

  it('describe el stock bajo con cantidad, mínimo y SKU', () => {
    const product = { id: 7, sku: 'SKU-7', name: 'Teclado' } as Product

    const result = lowStockNotifications([
      { inventory: { productId: 7, quantity: 2, minStock: 10, lowStock: true }, product },
    ])

    expect(result[0]).toMatchObject({
      id: 'stock-7',
      kind: 'stock',
      title: 'Stock bajo: Teclado',
      detail: 'Quedan 2 de un mínimo de 10 · SKU SKU-7',
      routeName: 'inventory',
    })
  })

  it('no genera notificación cuando no hay promoción vigente', () => {
    expect(promotionNotifications(null, 'shop')).toEqual([])
  })

  it('genera la notificación de la promoción vigente', () => {
    const result = promotionNotifications(
      {
        id: 3,
        name: 'Navidad',
        startAt: '2026-12-01T00:00:00Z',
        endAt: '2026-12-31T23:59:00Z',
        active: true,
      },
      'promotions',
    )

    expect(result).toHaveLength(1)
    expect(result[0]).toMatchObject({
      id: 'promotion-3',
      kind: 'promotion',
      title: 'Promoción vigente: Navidad',
      routeName: 'promotions',
    })
  })
})
