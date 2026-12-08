<script setup lang="ts">
import Button from 'primevue/button'
import { computed } from 'vue'
import { RouterLink, RouterView, useRoute, useRouter } from 'vue-router'

import logo from '@/assets/images/thomas-greg-logo.png'
import { useAuthStore } from '@/modules/auth/store/auth.store'

import { menuSections } from './menu'

const authStore = useAuthStore()
const route = useRoute()
const router = useRouter()

const visibleSections = computed(() =>
  menuSections.filter((section) => !section.adminOnly || authStore.isAdmin),
)

const initials = computed(() => authStore.user?.userName.slice(0, 2).toUpperCase() ?? '')

async function logout() {
  authStore.logout()
  await router.push({ name: 'login' })
}
</script>

<template>
  <div class="app-shell">
    <header class="top-bar">
      <div class="mx-auto flex max-w-[1400px] items-center gap-4 px-4 pt-4 lg:px-8">
        <div class="rounded-lg bg-white px-3 py-1.5 shadow">
          <img :src="logo" alt="Thomas Greg & Sons" class="h-9 w-auto" />
        </div>
        <p class="hidden font-display text-xs tracking-[0.25em] text-white/60 uppercase md:block">
          E-commerce PRT-209
        </p>
        <div class="ml-auto flex items-center gap-3">
          <div class="hidden text-right sm:block">
            <p class="text-sm font-semibold text-white">{{ authStore.user?.userName }}</p>
            <p class="text-xs text-white/60">
              {{ authStore.isAdmin ? 'Administrador' : 'Cliente' }}
            </p>
          </div>
          <span class="avatar">{{ initials }}</span>
          <Button
            icon="pi pi-sign-out"
            text
            rounded
            class="text-white!"
            aria-label="Cerrar sesión"
            v-tooltip.bottom="'Cerrar sesión'"
            @click="logout"
          />
        </div>
      </div>

      <nav class="mx-auto max-w-[1400px] px-4 lg:px-8" aria-label="Menú principal">
        <div class="tabs">
          <template v-for="(section, sectionIndex) in visibleSections" :key="section.title">
            <span v-if="sectionIndex > 0" class="section-divider" aria-hidden="true" />
            <RouterLink
              v-for="item in section.items"
              :key="item.routeName"
              :to="{ name: item.routeName }"
              class="tab"
              exact-active-class="is-active"
            >
              <i :class="item.icon" class="tab-icon" />
              <span class="tab-label">{{ item.label }}</span>
            </RouterLink>
          </template>
        </div>
      </nav>
    </header>

    <div class="mx-auto max-w-[1400px] px-4 py-6 lg:px-8">
      <div class="page-title">
        <h1>{{ route.meta.title }}</h1>
      </div>
      <main>
        <RouterView />
      </main>
    </div>
  </div>
</template>

<style scoped>
.app-shell {
  min-height: 100vh;
  background:
    radial-gradient(circle at 85% 10%, rgb(140 198 63 / 0.08), transparent 40%), var(--p-surface-50);
}

.top-bar {
  position: sticky;
  top: 0;
  z-index: 20;
  background:
    linear-gradient(100deg, #00241399, transparent 70%), linear-gradient(180deg, #00321a, #004f28);
  box-shadow: 0 10px 30px -15px rgb(0 36 19 / 0.6);
}

.avatar {
  display: flex;
  width: 2.5rem;
  height: 2.5rem;
  align-items: center;
  justify-content: center;
  border: 1px solid rgb(255 255 255 / 0.35);
  border-radius: 9999px;
  background: rgb(255 255 255 / 0.1);
  color: #ffffff;
  font-family: var(--font-display);
  font-size: 0.85rem;
  font-weight: 700;
}

.tabs {
  display: flex;
  align-items: stretch;
  margin-top: 1rem;
  overflow-x: auto;
  scrollbar-width: none;
}

.tabs::-webkit-scrollbar {
  display: none;
}

.tab {
  position: relative;
  display: flex;
  min-width: 6.5rem;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0.3rem;
  padding: 0.7rem 0.9rem 0.8rem;
  border-left: 1px solid rgb(255 255 255 / 0.15);
  color: rgb(255 255 255 / 0.75);
  transition:
    background-color 0.25s ease,
    color 0.25s ease;
}

.tab::before {
  position: absolute;
  top: 0;
  left: -1px;
  width: 3px;
  height: 0;
  background: #8cc63f;
  content: '';
  transition: height 0.25s ease;
}

.tab:hover {
  background-color: rgb(255 255 255 / 0.08);
  color: #ffffff;
}

.tab:hover::before {
  height: 40%;
}

.tab.is-active {
  background: linear-gradient(180deg, #8cc63f, #5fa83a);
  color: #00241a;
  box-shadow: 0 -6px 20px -6px rgb(140 198 63 / 0.7);
}

.tab.is-active::before {
  height: 100%;
  background: #ffffff;
}

.tab-icon {
  font-size: 1.15rem;
}

.tab-label {
  font-family: var(--font-display);
  font-size: 0.72rem;
  font-weight: 600;
  letter-spacing: 0.04em;
  white-space: nowrap;
}

.section-divider {
  flex: none;
  width: 1.5rem;
  border-left: 1px solid rgb(255 255 255 / 0.15);
  background: repeating-linear-gradient(135deg, transparent 0 6px, rgb(255 255 255 / 0.08) 6px 7px);
}

.page-title {
  position: relative;
  display: inline-block;
  margin-bottom: 1.5rem;
  padding: 0.25rem 1.25rem 0.5rem 0.75rem;
  border-bottom: 2px solid var(--p-primary-700);
  border-left: 2px solid var(--p-primary-700);
}

.page-title::after {
  position: absolute;
  right: -2px;
  bottom: -2px;
  width: 2px;
  height: 0.75rem;
  background: var(--p-primary-700);
  content: '';
}

.page-title h1 {
  color: var(--p-surface-800);
  font-size: 1.6rem;
  font-weight: 700;
}
</style>
