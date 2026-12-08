export interface Category {
  id: number
  code: string
  name: string
  description: string | null
  active: boolean
}

export interface CategoryRequest {
  code: string
  name: string
  description: string | null
}
