import axios from 'axios'

import type { ApiError } from './types'

const STATUS_MESSAGES: Record<number, string> = {
  0: 'No se pudo conectar con el servidor. Verifica que el backend esté encendido.',
  400: 'Algunos datos no son válidos. Revisa la información e intenta de nuevo.',
  401: 'Tu sesión expiró. Inicia sesión de nuevo.',
  403: 'No tienes permisos para realizar esta acción.',
  404: 'No encontramos lo que buscabas.',
  500: 'Ocurrió un problema inesperado. Intenta de nuevo.',
  502: 'No se pudo conectar con el servidor. Verifica que el backend esté encendido.',
  503: 'El servicio no está disponible en este momento. Intenta más tarde.',
  504: 'El servidor tardó demasiado en responder. Intenta de nuevo.',
}

export function normalizeError(error: unknown): ApiError {
  if (axios.isAxiosError<{ message?: string }>(error)) {
    const statusCode = error.response?.status ?? 0
    const serverMessage = error.response?.data?.message
    return {
      statusCode,
      message: serverMessage || STATUS_MESSAGES[statusCode] || STATUS_MESSAGES[500]!,
    }
  }
  return { statusCode: 0, message: STATUS_MESSAGES[500]! }
}
