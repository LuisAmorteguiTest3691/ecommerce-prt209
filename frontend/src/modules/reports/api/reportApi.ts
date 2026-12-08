import { http } from '@/modules/common/http/httpClient'

import type { ActiveProduct, FrequentCustomer, TopSellingProduct } from '../types/report.types'

const BASE_URL = '/reports'

export const reportApi = {
  getTopSellingProducts() {
    return http.get<TopSellingProduct[]>(`${BASE_URL}/top-selling-products`)
  },
  getFrequentCustomers() {
    return http.get<FrequentCustomer[]>(`${BASE_URL}/frequent-customers`)
  },
  getActiveProducts() {
    return http.get<ActiveProduct[]>(`${BASE_URL}/active-products`)
  },
}
