import { http } from '@/modules/common/http/httpClient'

import type { DiscountPeriod, DiscountPeriodRequest } from '../types/discount-period.types'

const BASE_URL = '/promotions/discount-periods'

export const discountPeriodApi = {
  getAll() {
    return http.get<DiscountPeriod[]>(BASE_URL)
  },
  getCurrent() {
    return http.get<DiscountPeriod | null>(`${BASE_URL}/current`)
  },
  create(request: DiscountPeriodRequest) {
    return http.post<DiscountPeriod>(BASE_URL, request)
  },
  update(id: number, request: DiscountPeriodRequest) {
    return http.put<DiscountPeriod>(`${BASE_URL}/${id}`, request)
  },
  activate(id: number) {
    return http.patch<DiscountPeriod>(`${BASE_URL}/${id}/activate`)
  },
  deactivate(id: number) {
    return http.patch<DiscountPeriod>(`${BASE_URL}/${id}/deactivate`)
  },
}
