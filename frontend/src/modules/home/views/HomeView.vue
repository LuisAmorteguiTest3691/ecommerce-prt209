<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink } from 'vue-router'

import { useAuthStore } from '@/modules/auth/store/auth.store'
import { menuSections } from '@/modules/common/layout/menu'

const authStore = useAuthStore()

const shortcuts = computed(() =>
  menuSections
    .filter((section) => !section.adminOnly || authStore.isAdmin)
    .flatMap((section) => section.items)
    .filter((item) => item.routeName !== 'home'),
)
</script>

<template>
  <section class="welcome mb-8 rounded-2xl p-8 text-white shadow-lg">
    <p class="font-display text-xs tracking-[0.2em] text-white/70 uppercase">E-commerce PRT-209</p>
    <h2 class="mt-2 text-3xl font-bold">Hola, {{ authStore.user?.userName }}</h2>
    <p class="mt-2 max-w-xl text-white/85">
      Desde aquí puedes acceder a todas las opciones disponibles para tu perfil.
    </p>
  </section>

  <div class="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
    <RouterLink
      v-for="item in shortcuts"
      :key="item.routeName"
      :to="{ name: item.routeName }"
      class="group flex items-center gap-4 rounded-2xl bg-white p-5 shadow-sm transition hover:-translate-y-0.5 hover:shadow-md"
    >
      <span
        class="flex h-12 w-12 items-center justify-center rounded-xl bg-primary-50 text-primary-700 transition group-hover:bg-primary-700 group-hover:text-white"
      >
        <i :class="item.icon" class="text-xl" />
      </span>
      <span class="font-semibold text-surface-800">{{ item.label }}</span>
    </RouterLink>
  </div>
</template>

<style scoped>
.welcome {
  background: linear-gradient(120deg, #00321a, #006935 60%, #2e8a5a);
}
</style>
