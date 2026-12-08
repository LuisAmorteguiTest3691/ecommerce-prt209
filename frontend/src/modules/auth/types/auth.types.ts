export interface LoginRequest {
  email: string
  password: string
}

export interface LoginResponse {
  token: string
  email: string
  userName: string
  userId: number
  roles: string[]
}

export interface SignUpRequest {
  userName: string
  email: string
  password: string
  passwordConfirm: string
}
