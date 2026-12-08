import { http } from '@/modules/common/http/httpClient'
import type { PagedResponse } from '@/modules/common/http/types'

import type { Order, OrderSearchParams } from '../types/order.types'

const BASE_URL = '/sales/orders'

export const orderApi = {
  search(params: OrderSearchParams) {
    return http.get<PagedResponse<Order>>(BASE_URL, params)
  },
  getById(id: number) {
    return http.get<Order>(`${BASE_URL}/${id}`)
  },
  cancel(id: number) {
    return http.patch<Order>(`${BASE_URL}/${id}/cancel`)
  },
}
