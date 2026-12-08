<script setup lang="ts">
import Button from 'primevue/button'
import Tab from 'primevue/tab'
import TabList from 'primevue/tablist'
import Tabs from 'primevue/tabs'
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { RouterLink, RouterView, useRoute, useRouter } from 'vue-router'

import logo from '@/assets/images/thomas-greg-logo.png'
import { useAuthStore } from '@/modules/auth/store/auth.store'

import { menuSections } from './menu'

const authStore = useAuthStore()
const route = useRoute()
const router = useRouter()

const track = ref<HTMLElement | null>(null)
const indicator = reactive({ left: 0, width: 0, visible: false })
const canScrollLeft = ref(false)
const canScrollRight = ref(false)

const visibleSections = computed(() =>
  menuSections.filter((section) => !section.adminOnly || authStore.isAdmin),
)

const initials = computed(() => authStore.user?.userName.slice(0, 2).toUpperCase() ?? '')

interface Crumb {
  value: string
  label: string
  icon: string
  disabled: boolean
}

const currentRouteName = computed(() => String(route.name ?? ''))

const crumbs = computed<Crumb[]>(() => {
  const home: Crumb = { value: 'home', label: 'Inicio', icon: 'pi pi-home', disabled: false }
  const section = menuSections.find((candidate) =>
    candidate.items.some((item) => item.routeName === currentRouteName.value),
  )
  const item = section?.items.find((candidate) => candidate.routeName === currentRouteName.value)
  if (!section || !item || item.routeName === 'home') {
    return [home]
  }
  return [
    home,
    { value: 'section', label: section.title, icon: section.icon, disabled: true },
    { value: item.routeName, label: item.label, icon: item.icon, disabled: false },
  ]
})

async function goToCrumb(crumb: Crumb) {
  if (!crumb.disabled && crumb.value !== currentRouteName.value) {
    await router.push({ name: crumb.value })
  }
}

function updateScrollState() {
  const element = track.value
  if (!element) {
    return
  }
  canScrollLeft.value = element.scrollLeft > 4
  canScrollRight.value = element.scrollLeft + element.clientWidth < element.scrollWidth - 4
}

function updateIndicator(behavior: ScrollBehavior = 'smooth') {
  const element = track.value
  const activeTab = element?.querySelector<HTMLElement>('.tab.is-active')
  if (!element || !activeTab) {
    indicator.visible = false
    return
  }
  indicator.left = activeTab.offsetLeft
  indicator.width = activeTab.offsetWidth
  indicator.visible = true
  element.scrollTo({
    left: activeTab.offsetLeft - (element.clientWidth - activeTab.offsetWidth) / 2,
    behavior,
  })
  updateScrollState()
}

function scrollTabs(direction: 1 | -1) {
  track.value?.scrollBy({ left: direction * track.value.clientWidth * 0.6, behavior: 'smooth' })
}

function onWheel(event: WheelEvent) {
  const element = track.value
  if (!element || element.scrollWidth <= element.clientWidth || event.deltaY === 0) {
    return
  }
  event.preventDefault()
  element.scrollBy({ left: event.deltaY, behavior: 'smooth' })
}

function onResize() {
  updateIndicator('instant')
}

watch(
  () => route.fullPath,
  async () => {
    await nextTick()
    updateIndicator()
  },
)

onMounted(async () => {
  await nextTick()
  updateIndicator('instant')
  window.addEventListener('resize', onResize)
  await document.fonts.ready
  updateIndicator('instant')
})

onBeforeUnmount(() => window.removeEventListener('resize', onResize))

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
        <p class="hidden text-xs font-medium tracking-wider text-white/60 uppercase md:block">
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

      <nav class="tabs-nav mx-auto max-w-[1400px] px-4 lg:px-8" aria-label="Menú principal">
        <button
          type="button"
          class="scroll-button is-left"
          :class="{ 'is-visible': canScrollLeft }"
          aria-label="Desplazar menú a la izquierda"
          @click="scrollTabs(-1)"
        >
          <i class="pi pi-chevron-left" />
        </button>

        <div
          ref="track"
          class="tabs"
          :class="{ 'fade-left': canScrollLeft, 'fade-right': canScrollRight }"
          @scroll.passive="updateScrollState"
          @wheel="onWheel"
        >
          <span
            class="tab-indicator"
            :class="{ 'is-visible': indicator.visible }"
            :style="{ translate: `${indicator.left}px 0`, width: `${indicator.width}px` }"
            aria-hidden="true"
          />
          <template v-for="section in visibleSections" :key="section.title">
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

        <button
          type="button"
          class="scroll-button is-right"
          :class="{ 'is-visible': canScrollRight }"
          aria-label="Desplazar menú a la derecha"
          @click="scrollTabs(1)"
        >
          <i class="pi pi-chevron-right" />
        </button>
      </nav>
    </header>

    <div class="mx-auto max-w-[1400px] px-4 py-6 lg:px-8">
      <Tabs :value="currentRouteName" class="page-tabs">
        <TabList>
          <Tab
            v-for="crumb in crumbs"
            :key="crumb.value"
            :value="crumb.value"
            :disabled="crumb.disabled"
            @click="goToCrumb(crumb)"
          >
            <i :class="crumb.icon" />
            <span>{{ crumb.label }}</span>
          </Tab>
        </TabList>
      </Tabs>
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
  font-size: 0.85rem;
  font-weight: 700;
}

.tabs-nav {
  position: relative;
}

.tabs {
  position: relative;
  display: flex;
  align-items: stretch;
  margin-top: 1rem;
  overflow-x: auto;
  scroll-behavior: smooth;
  scrollbar-width: none;
  --fade-left: 0px;
  --fade-right: 0px;
  mask-image: linear-gradient(
    90deg,
    transparent 0,
    #000 var(--fade-left),
    #000 calc(100% - var(--fade-right)),
    transparent 100%
  );
}

.tabs::-webkit-scrollbar {
  display: none;
}

.tabs.fade-left {
  --fade-left: 3rem;
}

.tabs.fade-right {
  --fade-right: 3rem;
}

.tab-indicator {
  position: absolute;
  top: 0;
  bottom: 0;
  left: 0;
  z-index: 0;
  background: linear-gradient(180deg, #8cc63f, #5fa83a);
  box-shadow: 0 -6px 20px -6px rgb(140 198 63 / 0.7);
  opacity: 0;
  pointer-events: none;
  transition:
    translate 0.55s cubic-bezier(0.22, 1, 0.36, 1),
    width 0.55s cubic-bezier(0.22, 1, 0.36, 1),
    opacity 0.3s ease;
}

.tab-indicator::before {
  position: absolute;
  top: 0;
  bottom: 0;
  left: 0;
  width: 3px;
  background: #ffffff;
  content: '';
}

.tab-indicator.is-visible {
  opacity: 1;
}

.tab {
  position: relative;
  z-index: 1;
  display: flex;
  min-width: 6.5rem;
  flex: none;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0.3rem;
  overflow: hidden;
  padding: 0.7rem 0.9rem 0.8rem;
  border-left: 1px solid rgb(255 255 255 / 0.15);
  color: rgb(255 255 255 / 0.75);
  transition:
    background-color 0.25s ease,
    color 0.35s ease;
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

.tab:hover::before {
  height: 40%;
}

.tab.is-active::before {
  height: 0;
}

.tab::after {
  position: absolute;
  top: -50%;
  left: -80%;
  width: 50%;
  height: 200%;
  background: linear-gradient(
    90deg,
    transparent,
    rgb(255 255 255 / 0.12) 30%,
    rgb(255 255 255 / 0.55) 50%,
    rgb(255 255 255 / 0.12) 70%,
    transparent
  );
  content: '';
  pointer-events: none;
  rotate: 20deg;
}

.tab:hover {
  background: rgb(255 255 255 / 0.08);
  color: #ffffff;
}

.tab:hover::after {
  animation: tab-flash 0.8s ease-out;
}

.tab:focus-visible {
  outline: 2px solid #8cc63f;
  outline-offset: -2px;
}

.tab.is-active {
  background: transparent;
  color: #00241a;
}

.tab-icon {
  font-size: 1.15rem;
  transition: translate 0.35s cubic-bezier(0.22, 1, 0.36, 1);
}

.tab:hover .tab-icon {
  translate: 0 -2px;
}

.tab-label {
  font-size: 0.72rem;
  font-weight: 600;
  letter-spacing: 0.01em;
  white-space: nowrap;
}

.scroll-button {
  position: absolute;
  bottom: 1.1rem;
  z-index: 3;
  display: flex;
  width: 2.25rem;
  height: 2.25rem;
  align-items: center;
  justify-content: center;
  border: 1px solid rgb(255 255 255 / 0.3);
  border-radius: 9999px;
  background: rgb(0 36 19 / 0.85);
  box-shadow: 0 6px 16px -6px rgb(0 0 0 / 0.6);
  color: #ffffff;
  cursor: pointer;
  opacity: 0;
  pointer-events: none;
  scale: 0.8;
  transition:
    opacity 0.3s ease,
    scale 0.3s cubic-bezier(0.22, 1, 0.36, 1),
    background-color 0.2s ease;
}

.scroll-button.is-visible {
  opacity: 1;
  pointer-events: auto;
  scale: 1;
}

.scroll-button:hover {
  background: #5fa83a;
}

.scroll-button.is-left {
  left: 0.25rem;
}

.scroll-button.is-right {
  right: 0.25rem;
}

.page-tabs {
  --p-tabs-tablist-background: transparent;
  --p-tabs-tab-active-color: var(--p-primary-800);
  --p-tabs-tab-hover-color: var(--p-primary-700);
  --p-tabs-active-bar-background: var(--p-primary-700);
  margin-bottom: 1.5rem;
}

.page-tabs :deep(.p-tab) {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.95rem;
  font-weight: 600;
}

.page-tabs :deep(.p-tab.p-disabled) {
  opacity: 0.75;
}

.page-tabs :deep(.p-tab i) {
  font-size: 0.95rem;
}

@keyframes tab-flash {
  from {
    left: -80%;
  }
  to {
    left: 130%;
  }
}

@media (prefers-reduced-motion: reduce) {
  .tabs {
    scroll-behavior: auto;
  }

  .tab:hover::after {
    animation: none;
  }

  .tab-indicator,
  .scroll-button {
    transition: none;
  }
}
</style>
