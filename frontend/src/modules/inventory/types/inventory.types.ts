export interface Inventory {
  productId: number
  quantity: number
  minStock: number
  lowStock: boolean
}

export const MovementType = {
  Entry: 1,
  Exit: 2,
  Adjustment: 3,
} as const

export type MovementTypeId = (typeof MovementType)[keyof typeof MovementType]

export interface InventoryMovement {
  id: number
  orderId: number | null
  productId: number
  movementTypeId: MovementTypeId
  quantity: number
  reason: string | null
  occurredAt: string
  createdBy: string
}

export interface InventoryMovementRequest {
  productId: number
  quantity: number
  reason: string | null
}

export interface InventoryAdjustmentRequest {
  productId: number
  newQuantity: number
  reason: string
}

export interface MinStockRequest {
  minStock: number
}

export type InventoryOperation = 'entry' | 'exit' | 'adjust' | 'minStock'
