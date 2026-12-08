import { http } from '@/modules/common/http/httpClient'

import type { CreateUserRequest, Role, UpdateUserRequest, User } from '../types/user.types'

const BASE_URL = '/security/users'

export const userApi = {
  getAll() {
    return http.get<User[]>(BASE_URL)
  },
  create(request: CreateUserRequest) {
    return http.post<User>(BASE_URL, request)
  },
  update(id: number, request: UpdateUserRequest) {
    return http.put<User>(`${BASE_URL}/${id}`, request)
  },
  activate(id: number) {
    return http.patch<User>(`${BASE_URL}/${id}/activate`)
  },
  deactivate(id: number) {
    return http.patch<User>(`${BASE_URL}/${id}/deactivate`)
  },
  getRoles() {
    return http.get<Role[]>('/security/roles')
  },
}
