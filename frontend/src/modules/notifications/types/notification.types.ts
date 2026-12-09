import type { Product } from '@/modules/catalog/types/product.types'
import type { Inventory } from '@/modules/inventory/types/inventory.types'
import { OrderStatus, type Order } from '@/modules/orders/types/order.types'
import type { DiscountPeriod } from '@/modules/promotions/types/discount-period.types'
import { formatCurrency, formatDateTime } from '@/modules/common/utils/format'

export type NotificationKind = 'order' | 'stock' | 'promotion'

export interface AppNotification {
  id: string
  kind: NotificationKind
  title: string
  detail: string
  date: string | null
  routeName: string
}

export interface LowStockEntry {
  inventory: Inventory
  product: Product
}

export function pendingOrderNotifications(orders: Order[], routeName: string): AppNotification[] {
  return orders
    .filter((order) => order.status === OrderStatus.Pending)
    .map((order) => ({
      id: `order-${order.id}`,
      kind: 'order',
      title: `Pedido ${order.orderNumber} pendiente de pago`,
      detail: `Total ${formatCurrency(order.total)}`,
      date: order.orderDate,
      routeName,
    }))
}

export function lowStockNotifications(entries: LowStockEntry[]): AppNotification[] {
  return entries.map(({ inventory, product }) => ({
    id: `stock-${inventory.productId}`,
    kind: 'stock',
    title: `Stock bajo: ${product.name}`,
    detail: `Quedan ${inventory.quantity} de un mínimo de ${inventory.minStock} · SKU ${product.sku}`,
    date: null,
    routeName: 'inventory',
  }))
}

export function promotionNotifications(
  period: DiscountPeriod | null,
  routeName: string,
): AppNotification[] {
  if (!period) {
    return []
  }
  return [
    {
      id: `promotion-${period.id}`,
      kind: 'promotion',
      title: `Promoción vigente: ${period.name}`,
      detail: `Disponible hasta ${formatDateTime(period.endAt)}`,
      date: null,
      routeName,
    },
  ]
}
