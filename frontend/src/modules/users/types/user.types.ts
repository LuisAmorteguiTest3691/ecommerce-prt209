export interface User {
  id: number
  userName: string
  email: string
  active: boolean
  roles: string[]
  lastLoginAt: string | null
  lockoutEndAt: string | null
}

export interface CreateUserRequest {
  userName: string
  email: string
  password: string
  roles: string[]
}

export interface UpdateUserRequest {
  userName: string
  email: string
  roles: string[]
}

export interface Role {
  id: number
  code: string
  name: string
  description: string | null
}
