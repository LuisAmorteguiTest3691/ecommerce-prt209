export const AuditActionCode = {
  Insert: 'INSERT',
  Update: 'UPDATE',
  Delete: 'DELETE',
  Login: 'LOGIN',
} as const

export type AuditActionCodeValue = (typeof AuditActionCode)[keyof typeof AuditActionCode]

export const AUDIT_ACTION_META: Record<AuditActionCodeValue, { label: string; severity: string }> =
  {
    [AuditActionCode.Insert]: { label: 'Creación', severity: 'success' },
    [AuditActionCode.Update]: { label: 'Actualización', severity: 'info' },
    [AuditActionCode.Delete]: { label: 'Eliminación', severity: 'danger' },
    [AuditActionCode.Login]: { label: 'Inicio de sesión', severity: 'secondary' },
  }

export const AUDIT_ENTITY_LABELS: Record<string, string> = {
  User: 'Usuario',
  Order: 'Pedido',
}

export interface AuditLog {
  id: number
  userId: number | null
  action: AuditActionCodeValue | null
  entityName: string
  entityId: string
  oldValues: string | null
  newValues: string | null
  occurredAt: string
}

export interface AuditLogSearchParams {
  entityName?: string
  userId?: number
  page: number
  size: number
}
