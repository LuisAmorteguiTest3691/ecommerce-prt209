import { AxiosError, AxiosHeaders, type AxiosResponse } from 'axios'
import { describe, expect, it } from 'vitest'

import { normalizeError } from '../errorHandler'

function axiosErrorWith(status: number, data: unknown = {}): AxiosError {
  const config = { headers: new AxiosHeaders() }
  const response: AxiosResponse = { status, statusText: '', headers: {}, config, data }
  return new AxiosError('Request failed', 'ERR_BAD_RESPONSE', config, null, response)
}

describe('normalizeError', () => {
  it('usa el mensaje que envía el backend', () => {
    const error = axiosErrorWith(400, { message: 'El correo ya está registrado' })

    expect(normalizeError(error)).toEqual({
      statusCode: 400,
      message: 'El correo ya está registrado',
    })
  })

  it('usa un mensaje amigable según el código cuando el backend no envía mensaje', () => {
    expect(normalizeError(axiosErrorWith(403))).toEqual({
      statusCode: 403,
      message: 'No tienes permisos para realizar esta acción.',
    })
  })

  it('usa el mensaje genérico para códigos desconocidos', () => {
    expect(normalizeError(axiosErrorWith(418)).message).toBe(
      'Ocurrió un problema inesperado. Intenta de nuevo.',
    )
  })

  it('indica que el backend está apagado cuando no hay respuesta', () => {
    const error = new AxiosError('Network Error', 'ERR_NETWORK')

    expect(normalizeError(error)).toEqual({
      statusCode: 0,
      message: 'No se pudo conectar con el servidor. Verifica que el backend esté encendido.',
    })
  })

  it('trata cualquier otro error como inesperado', () => {
    expect(normalizeError(new Error('boom'))).toEqual({
      statusCode: 0,
      message: 'Ocurrió un problema inesperado. Intenta de nuevo.',
    })
  })
})
