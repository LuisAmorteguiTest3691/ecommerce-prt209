import { http } from '@/modules/common/http/httpClient'
import type { PagedResponse } from '@/modules/common/http/types'

import type { Product, ProductRequest, ProductSearchParams } from '../types/product.types'

const BASE_URL = '/catalog/products'

export const productApi = {
  search(params: ProductSearchParams) {
    return http.get<PagedResponse<Product>>(BASE_URL, params)
  },
  getById(id: number) {
    return http.get<Product>(`${BASE_URL}/${id}`)
  },
  create(request: ProductRequest) {
    return http.post<Product>(BASE_URL, request)
  },
  update(id: number, request: ProductRequest) {
    return http.put<Product>(`${BASE_URL}/${id}`, request)
  },
  activate(id: number) {
    return http.patch<Product>(`${BASE_URL}/${id}/activate`)
  },
  deactivate(id: number) {
    return http.patch<Product>(`${BASE_URL}/${id}/deactivate`)
  },
}
