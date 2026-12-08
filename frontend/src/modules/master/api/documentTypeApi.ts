import { http } from '@/modules/common/http/httpClient'

import type { DocumentType } from '../types/document-type.types'

export const documentTypeApi = {
  getAll() {
    return http.get<DocumentType[]>('/master/document-types')
  },
}
