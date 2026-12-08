export interface ApiResponse<T> {
  message: string
  statusCode: number
  response: T
  success: boolean
  timestamp: string
}

export interface ApiError {
  statusCode: number
  message: string
}

export interface PagedResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}
