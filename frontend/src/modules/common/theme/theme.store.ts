import { defineStore } from 'pinia'
import { computed, ref, watch } from 'vue'

const THEME_KEY = 'ecommerce.theme'

export type ThemeMode = 'dark' | 'light'

function readTheme(): ThemeMode {
  return localStorage.getItem(THEME_KEY) === 'light' ? 'light' : 'dark'
}

export const useThemeStore = defineStore('theme', () => {
  const mode = ref<ThemeMode>(readTheme())

  const isDark = computed(() => mode.value === 'dark')

  function toggle() {
    mode.value = isDark.value ? 'light' : 'dark'
  }

  watch(mode, (value) => localStorage.setItem(THEME_KEY, value))

  return { mode, isDark, toggle }
})
