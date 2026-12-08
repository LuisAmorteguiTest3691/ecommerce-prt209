export interface Customer {
  id: number
  userId: number
  documentTypeId: number
  documentNumber: string
  firstName: string
  lastName: string
  fullName: string
  phone: string | null
  address: string | null
  active: boolean
}

export interface CustomerRequest {
  documentTypeId: number
  documentNumber: string
  firstName: string
  lastName: string
  phone: string | null
  address: string | null
}
