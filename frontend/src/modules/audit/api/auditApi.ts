import { http } from '@/modules/common/http/httpClient'
import type { PagedResponse } from '@/modules/common/http/types'

import type { AuditLog, AuditLogSearchParams } from '../types/audit.types'

export const auditApi = {
  search(params: AuditLogSearchParams) {
    return http.get<PagedResponse<AuditLog>>('/audit/logs', params)
  },
}
