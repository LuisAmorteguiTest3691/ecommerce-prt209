import { createPinia, setActivePinia } from 'pinia'
import { beforeEach, describe, expect, it } from 'vitest'
import { nextTick } from 'vue'

import { useAuthStore } from '@/modules/auth/store/auth.store'
import type { Product } from '@/modules/catalog/types/product.types'

import { MAX_PRODUCTS_PER_ORDER, MAX_QUANTITY_PER_PRODUCT, useCartStore } from '../cart.store'

function product(id: number, price = 10000): Product {
  return {
    id,
    sku: `SKU-${id}`,
    categoryId: 1,
    name: `Producto ${id}`,
    description: null,
    price,
    active: true,
  }
}

function signIn(userId: number) {
  useAuthStore().user = {
    token: 't',
    email: `u${userId}@correo.com`,
    userName: `u${userId}`,
    userId,
    roles: ['CUSTOMER'],
  }
}

describe('useCartStore', () => {
  beforeEach(() => {
    localStorage.clear()
    setActivePinia(createPinia())
  })

  it('empieza vacío', () => {
    const cart = useCartStore()

    expect(cart.isEmpty).toBe(true)
    expect(cart.count).toBe(0)
    expect(cart.subtotal).toBe(0)
  })

  it('agrega un producto nuevo con cantidad 1', () => {
    const cart = useCartStore()

    expect(cart.add(product(1))).toBe(true)
    expect(cart.quantityOf(1)).toBe(1)
    expect(cart.isEmpty).toBe(false)
  })

  it('suma la cantidad cuando el producto ya está en el carrito', () => {
    const cart = useCartStore()

    cart.add(product(1))
    cart.add(product(1))

    expect(cart.items).toHaveLength(1)
    expect(cart.quantityOf(1)).toBe(2)
  })

  it('calcula unidades y subtotal', () => {
    const cart = useCartStore()

    cart.add(product(1, 129900))
    cart.add(product(1, 129900))
    cart.add(product(2, 50000))

    expect(cart.count).toBe(3)
    expect(cart.subtotal).toBe(309800)
  })

  it('no permite superar la cantidad máxima por producto', () => {
    const cart = useCartStore()
    cart.add(product(1))

    cart.setQuantity(1, MAX_QUANTITY_PER_PRODUCT + 500)

    expect(cart.quantityOf(1)).toBe(MAX_QUANTITY_PER_PRODUCT)
  })

  it('no permite cantidades menores a 1', () => {
    const cart = useCartStore()
    cart.add(product(1))

    cart.setQuantity(1, 0)

    expect(cart.quantityOf(1)).toBe(1)
  })

  it('rechaza un producto distinto cuando ya hay el máximo permitido', () => {
    const cart = useCartStore()
    for (let id = 1; id <= MAX_PRODUCTS_PER_ORDER; id++) {
      cart.add(product(id))
    }

    expect(cart.add(product(MAX_PRODUCTS_PER_ORDER + 1))).toBe(false)
    expect(cart.items).toHaveLength(MAX_PRODUCTS_PER_ORDER)
    expect(cart.add(product(1))).toBe(true)
  })

  it('quita productos y se vacía', () => {
    const cart = useCartStore()
    cart.add(product(1))
    cart.add(product(2))

    cart.remove(1)
    expect(cart.quantityOf(1)).toBe(0)
    expect(cart.items).toHaveLength(1)

    cart.clear()
    expect(cart.isEmpty).toBe(true)
  })

  it('guarda el carrito en el navegador para el usuario actual', async () => {
    signIn(7)
    const cart = useCartStore()

    cart.add(product(1))
    await nextTick()

    const saved = JSON.parse(localStorage.getItem('ecommerce.cart.7') ?? '[]')
    expect(saved).toHaveLength(1)
    expect(saved[0].quantity).toBe(1)
  })

  it('mantiene un carrito separado por cada usuario', async () => {
    signIn(7)
    const cart = useCartStore()
    cart.add(product(1))
    await nextTick()

    signIn(8)
    await nextTick()
    expect(cart.isEmpty).toBe(true)

    signIn(7)
    await nextTick()
    expect(cart.quantityOf(1)).toBe(1)
  })

  it('ignora un carrito guardado con datos dañados', () => {
    signIn(7)
    localStorage.setItem('ecommerce.cart.7', '{no es json')

    expect(useCartStore().isEmpty).toBe(true)
  })
})
