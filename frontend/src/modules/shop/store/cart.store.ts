import { defineStore } from 'pinia'
import { computed, ref, watch } from 'vue'

import { useAuthStore } from '@/modules/auth/store/auth.store'
import type { Product } from '@/modules/catalog/types/product.types'

const CART_KEY_PREFIX = 'ecommerce.cart.'

export const MAX_QUANTITY_PER_PRODUCT = 1000
export const MAX_PRODUCTS_PER_ORDER = 50

export interface CartItem {
  product: Product
  quantity: number
}

function readCart(key: string): CartItem[] {
  try {
    return JSON.parse(localStorage.getItem(key) ?? '[]') as CartItem[]
  } catch {
    return []
  }
}

export const useCartStore = defineStore('cart', () => {
  const authStore = useAuthStore()

  const storageKey = computed(() => `${CART_KEY_PREFIX}${authStore.user?.userId ?? 'guest'}`)
  const items = ref<CartItem[]>(readCart(storageKey.value))

  const count = computed(() => items.value.reduce((sum, item) => sum + item.quantity, 0))
  const subtotal = computed(() =>
    items.value.reduce((sum, item) => sum + item.product.price * item.quantity, 0),
  )
  const isEmpty = computed(() => items.value.length === 0)

  function quantityOf(productId: number): number {
    return items.value.find((item) => item.product.id === productId)?.quantity ?? 0
  }

  function add(product: Product): boolean {
    const existing = items.value.find((item) => item.product.id === product.id)
    if (existing) {
      existing.quantity = Math.min(existing.quantity + 1, MAX_QUANTITY_PER_PRODUCT)
      return true
    }
    if (items.value.length >= MAX_PRODUCTS_PER_ORDER) {
      return false
    }
    items.value.push({ product, quantity: 1 })
    return true
  }

  function setQuantity(productId: number, quantity: number) {
    const item = items.value.find((candidate) => candidate.product.id === productId)
    if (item) {
      item.quantity = Math.min(Math.max(quantity, 1), MAX_QUANTITY_PER_PRODUCT)
    }
  }

  function remove(productId: number) {
    items.value = items.value.filter((item) => item.product.id !== productId)
  }

  function clear() {
    items.value = []
  }

  watch(storageKey, (key) => {
    items.value = readCart(key)
  })

  watch(items, (value) => localStorage.setItem(storageKey.value, JSON.stringify(value)), {
    deep: true,
  })

  return { items, count, subtotal, isEmpty, quantityOf, add, setQuantity, remove, clear }
})
