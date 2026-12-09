import { createPinia, setActivePinia } from 'pinia'
import { beforeEach, describe, expect, it } from 'vitest'
import { nextTick } from 'vue'

import { useThemeStore } from '../theme.store'

describe('useThemeStore', () => {
  beforeEach(() => {
    localStorage.clear()
    setActivePinia(createPinia())
  })

  it('usa el tema oscuro cuando no hay preferencia guardada', () => {
    const store = useThemeStore()

    expect(store.mode).toBe('dark')
    expect(store.isDark).toBe(true)
  })

  it('carga el tema claro guardado', () => {
    localStorage.setItem('ecommerce.theme', 'light')

    const store = useThemeStore()

    expect(store.mode).toBe('light')
    expect(store.isDark).toBe(false)
  })

  it('alterna el tema y guarda la preferencia', async () => {
    const store = useThemeStore()

    store.toggle()
    await nextTick()

    expect(store.mode).toBe('light')
    expect(localStorage.getItem('ecommerce.theme')).toBe('light')

    store.toggle()
    await nextTick()

    expect(store.mode).toBe('dark')
    expect(localStorage.getItem('ecommerce.theme')).toBe('dark')
  })
})
