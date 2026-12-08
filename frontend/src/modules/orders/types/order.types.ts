import type { TableColumnOption } from '@/modules/common/types/table.types'

export const OrderStatus = {
  Pending: 'PENDING',
  Paid: 'PAID',
  Cancelled: 'CANCELLED',
} as const

export type OrderStatusCode = (typeof OrderStatus)[keyof typeof OrderStatus]

export const ORDER_STATUS_IDS: Record<OrderStatusCode, number> = {
  [OrderStatus.Pending]: 1,
  [OrderStatus.Paid]: 2,
  [OrderStatus.Cancelled]: 3,
}

export const ORDER_STATUS_META: Record<OrderStatusCode, { label: string; severity: string }> = {
  [OrderStatus.Pending]: { label: 'Pendiente', severity: 'warn' },
  [OrderStatus.Paid]: { label: 'Pagado', severity: 'success' },
  [OrderStatus.Cancelled]: { label: 'Cancelado', severity: 'secondary' },
}

export const ORDER_STATUS_OPTIONS: TableColumnOption[] = Object.entries(ORDER_STATUS_META).map(
  ([value, meta]) => ({ value, label: meta.label, severity: meta.severity }),
)

export interface OrderItem {
  productId: number
  productSku: string
  productName: string
  quantity: number
  unitPrice: number
  lineTotal: number
}

export interface OrderDiscount {
  discountTypeId: number
  code: string
  name: string
  percentage: number
  amount: number
}

export interface Order {
  id: number
  orderNumber: string
  customerId: number
  discountPeriodId: number | null
  status: OrderStatusCode
  orderDate: string
  randomOrder: boolean
  subtotal: number
  discountTotal: number
  total: number
  items: OrderItem[]
  discounts: OrderDiscount[]
}

export interface OrderSearchParams {
  statusId?: number
  page: number
  size: number
}

export interface OrderItemRequest {
  productId: number
  quantity: number
}

export interface OrderRequest {
  items: OrderItemRequest[]
  randomOrder: boolean
}
