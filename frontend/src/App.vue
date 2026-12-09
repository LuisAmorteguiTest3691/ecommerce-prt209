<script setup lang="ts">
import ConfirmDialog from 'primevue/confirmdialog'
import Toast from 'primevue/toast'
import { watchEffect } from 'vue'
import { RouterView, useRoute } from 'vue-router'

import { useThemeStore } from '@/modules/common/theme/theme.store'

const route = useRoute()
const themeStore = useThemeStore()

watchEffect(() => {
  const darkTheme = route.matched.length > 0 && !route.meta.public && themeStore.isDark
  document.documentElement.classList.toggle('app-dark', darkTheme)
})
</script>

<template>
  <Toast />
  <ConfirmDialog />
  <RouterView />
</template>
