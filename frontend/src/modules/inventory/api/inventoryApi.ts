import { http } from '@/modules/common/http/httpClient'

import type {
  Inventory,
  InventoryAdjustmentRequest,
  InventoryMovement,
  InventoryMovementRequest,
  MinStockRequest,
} from '../types/inventory.types'

const BASE_URL = '/inventory'

export const inventoryApi = {
  getByProduct(productId: number) {
    return http.get<Inventory>(`${BASE_URL}/products/${productId}`)
  },
  getMovements(productId: number) {
    return http.get<InventoryMovement[]>(`${BASE_URL}/products/${productId}/movements`)
  },
  getLowStock() {
    return http.get<Inventory[]>(`${BASE_URL}/low-stock`)
  },
  registerEntry(request: InventoryMovementRequest) {
    return http.post<Inventory>(`${BASE_URL}/entries`, request)
  },
  registerExit(request: InventoryMovementRequest) {
    return http.post<Inventory>(`${BASE_URL}/exits`, request)
  },
  adjust(request: InventoryAdjustmentRequest) {
    return http.post<Inventory>(`${BASE_URL}/adjustments`, request)
  },
  updateMinStock(productId: number, request: MinStockRequest) {
    return http.patch<Inventory>(`${BASE_URL}/products/${productId}/min-stock`, request)
  },
}
