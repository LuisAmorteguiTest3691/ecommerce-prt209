import { http } from '@/modules/common/http/httpClient'
import type { PagedResponse } from '@/modules/common/http/types'

import type { Order, OrderRequest, OrderSearchParams } from '../types/order.types'

const BASE_URL = '/sales/orders'
const MY_ORDERS_URL = `${BASE_URL}/me`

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
  getMine() {
    return http.get<Order[]>(MY_ORDERS_URL)
  },
  createMine(request: OrderRequest) {
    return http.post<Order>(MY_ORDERS_URL, request)
  },
  payMine(id: number) {
    return http.patch<Order>(`${MY_ORDERS_URL}/${id}/pay`)
  },
  cancelMine(id: number) {
    return http.patch<Order>(`${MY_ORDERS_URL}/${id}/cancel`)
  },
}
