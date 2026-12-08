import { http } from '@/modules/common/http/httpClient'

import type { Category, CategoryRequest } from '../types/category.types'

const BASE_URL = '/catalog/categories'

export const categoryApi = {
  getAll() {
    return http.get<Category[]>(BASE_URL)
  },
  create(request: CategoryRequest) {
    return http.post<Category>(BASE_URL, request)
  },
  update(id: number, request: CategoryRequest) {
    return http.put<Category>(`${BASE_URL}/${id}`, request)
  },
  activate(id: number) {
    return http.patch<Category>(`${BASE_URL}/${id}/activate`)
  },
  deactivate(id: number) {
    return http.patch<Category>(`${BASE_URL}/${id}/deactivate`)
  },
}
