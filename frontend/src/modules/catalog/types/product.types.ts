export interface Product {
  id: number
  sku: string
  categoryId: number
  name: string
  description: string | null
  price: number
  active: boolean
}

export interface ProductRequest {
  sku: string
  categoryId: number
  name: string
  description: string | null
  price: number
}

export interface ProductSearchParams {
  name?: string
  sku?: string
  categoryId?: number
  active?: boolean
  page: number
  size: number
}
