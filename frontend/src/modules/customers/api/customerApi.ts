import { http } from '@/modules/common/http/httpClient'

import type { Customer, CustomerRequest } from '../types/customer.types'

const BASE_URL = '/sales/customers/me'

export const customerApi = {
  getMine() {
    return http.get<Customer>(BASE_URL)
  },
  createMine(request: CustomerRequest) {
    return http.post<Customer>(BASE_URL, request)
  },
  updateMine(request: CustomerRequest) {
    return http.put<Customer>(BASE_URL, request)
  },
}
