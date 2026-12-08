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
