export interface TopSellingProduct {
  productId: number
  sku: string
  name: string
  totalQuantity: number
  totalAmount: number
}

export interface FrequentCustomer {
  customerId: number
  fullName: string
  documentNumber: string
  totalOrders: number
  totalSpent: number
}

export interface ActiveProduct {
  id: number
  sku: string
  name: string
  categoryId: number
  price: number
  stock: number
}

export interface RankingEntry {
  key: number
  title: string
  subtitle: string
  value: number
  valueLabel: string
}
