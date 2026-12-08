<script setup lang="ts">
import Button from 'primevue/button'
import { computed, ref, watch } from 'vue'
import { RouterLink, RouterView, useRoute, useRouter } from 'vue-router'

import logo from '@/assets/images/thomas-greg-logo.png'
import { useAuthStore } from '@/modules/auth/store/auth.store'

import { menuSections } from './menu'

const authStore = useAuthStore()
const route = useRoute()
const router = useRouter()

const sidebarOpen = ref(false)

const visibleSections = computed(() =>
  menuSections.filter((section) => !section.adminOnly || authStore.isAdmin),
)

const initials = computed(() => authStore.user?.userName.slice(0, 2).toUpperCase() ?? '')

watch(
  () => route.fullPath,
  () => {
    sidebarOpen.value = false
  },
)

async function logout() {
  authStore.logout()
  await router.push({ name: 'login' })
}
</script>

<template>
  <div class="min-h-screen bg-surface-50">
    <div
      v-if="sidebarOpen"
      class="fixed inset-0 z-30 bg-black/40 lg:hidden"
      @click="sidebarOpen = false"
    />

    <aside class="sidebar" :class="{ 'is-open': sidebarOpen }">
      <div class="mx-4 mt-5 mb-6 rounded-xl bg-white px-4 py-3">
        <img :src="logo" alt="Thomas Greg & Sons" class="mx-auto w-40" />
      </div>

      <nav class="flex-1 overflow-y-auto px-3 pb-6">
        <div v-for="section in visibleSections" :key="section.title" class="mb-6">
          <p class="mb-2 px-3 font-display text-xs tracking-[0.15em] text-white/60 uppercase">
            {{ section.title }}
          </p>
          <RouterLink
            v-for="item in section.items"
            :key="item.routeName"
            :to="{ name: item.routeName }"
            class="menu-link"
            active-class="is-active"
          >
            <i :class="item.icon" />
            <span>{{ item.label }}</span>
          </RouterLink>
        </div>
      </nav>
    </aside>

    <div class="lg:pl-64">
      <header
        class="sticky top-0 z-20 flex h-16 items-center gap-3 border-b border-surface-200 bg-white/90 px-4 backdrop-blur lg:px-8"
      >
        <Button
          icon="pi pi-bars"
          text
          rounded
          class="lg:hidden"
          aria-label="Abrir menú"
          @click="sidebarOpen = true"
        />
        <h1 class="flex-1 truncate text-lg font-semibold text-surface-800">
          {{ route.meta.title }}
        </h1>
        <div class="flex items-center gap-3">
          <div class="hidden text-right sm:block">
            <p class="text-sm font-semibold text-surface-800">{{ authStore.user?.userName }}</p>
            <p class="text-xs text-surface-500">
              {{ authStore.isAdmin ? 'Administrador' : 'Cliente' }}
            </p>
          </div>
          <span
            class="flex h-10 w-10 items-center justify-center rounded-full bg-primary-700 font-display text-sm font-bold text-white"
          >
            {{ initials }}
          </span>
          <Button
            icon="pi pi-sign-out"
            severity="secondary"
            text
            rounded
            aria-label="Cerrar sesión"
            v-tooltip.bottom="'Cerrar sesión'"
            @click="logout"
          />
        </div>
      </header>

      <main class="p-4 lg:p-8">
        <RouterView />
      </main>
    </div>
  </div>
</template>

<style scoped>
.sidebar {
  position: fixed;
  inset: 0 auto 0 0;
  z-index: 40;
  display: flex;
  width: 16rem;
  flex-direction: column;
  background: linear-gradient(180deg, #00321a 0%, #004f28 55%, #006935 100%);
  translate: -100% 0;
  transition: translate 0.3s ease;
}

.sidebar.is-open {
  translate: 0 0;
}

@media (min-width: 1024px) {
  .sidebar {
    translate: 0 0;
  }
}

.menu-link {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 0.25rem;
  padding: 0.65rem 0.75rem;
  border-radius: 0.75rem;
  color: rgb(255 255 255 / 0.85);
  font-size: 0.925rem;
  transition:
    background-color 0.2s ease,
    color 0.2s ease;
}

.menu-link:hover {
  background-color: rgb(255 255 255 / 0.1);
  color: #ffffff;
}

.menu-link.is-active {
  background-color: #ffffff;
  color: #004f28;
  font-weight: 600;
}
</style>
