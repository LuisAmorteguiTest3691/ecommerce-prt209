import axios from 'axios'

import { normalizeError } from './errorHandler'
import { tokenStorage } from './tokenStorage'
import type { ApiResponse } from './types'

const client = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' },
})

client.interceptors.request.use((config) => {
  const token = tokenStorage.get()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

client.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      tokenStorage.clear()
    }
    return Promise.reject(normalizeError(error))
  },
)

async function get<T>(url: string, params?: object): Promise<ApiResponse<T>> {
  const { data } = await client.get<ApiResponse<T>>(url, { params })
  return data
}

async function post<T>(url: string, body?: unknown): Promise<ApiResponse<T>> {
  const { data } = await client.post<ApiResponse<T>>(url, body)
  return data
}

async function put<T>(url: string, body?: unknown): Promise<ApiResponse<T>> {
  const { data } = await client.put<ApiResponse<T>>(url, body)
  return data
}

async function patch<T>(url: string, body?: unknown): Promise<ApiResponse<T>> {
  const { data } = await client.patch<ApiResponse<T>>(url, body)
  return data
}

async function remove<T>(url: string): Promise<ApiResponse<T>> {
  const { data } = await client.delete<ApiResponse<T>>(url)
  return data
}

export const http = { get, post, put, patch, delete: remove }
