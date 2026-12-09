<script setup lang="ts">
import Menu from 'primevue/menu'
import type { MenuItem as PrimeMenuItem } from 'primevue/menuitem'
import Tab from 'primevue/tab'
import TabList from 'primevue/tablist'
import Tabs from 'primevue/tabs'
import { computed, onBeforeUnmount, ref, watch, type CSSProperties } from 'vue'
import { RouterLink, RouterView, useRoute, useRouter } from 'vue-router'

import logo from '@/assets/images/thomas-greg-logo.png'
import { useAuthStore } from '@/modules/auth/store/auth.store'
import { useThemeStore } from '@/modules/common/theme/theme.store'
import NotificationBell from '@/modules/notifications/components/NotificationBell.vue'

import { menuSections } from './menu'

const RING_RADIUS_PX = 300
const RING_STEP_DEG = 26
const RING_LIFT_PX = 26
const RING_TILT_FACTOR = 0.6
const RING_VISIBLE_DEG = 105
const WHEEL_THROTTLE_MS = 140
const RETURN_TO_ACTIVE_MS = 2500
const DRAG_PX_PER_STEP = 110
const DRAG_THRESHOLD_PX = 6
const DRAG_MOMENTUM_MS = 180

const authStore = useAuthStore()
const themeStore = useThemeStore()
const route = useRoute()
const router = useRouter()

const visibleSections = computed(() =>
  menuSections.filter((section) => !section.adminOnly || authStore.isAdmin),
)

const ringItems = computed(() => visibleSections.value.flatMap((section) => section.items))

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

const activeIndex = computed(() =>
  ringItems.value.findIndex((item) => item.routeName === currentRouteName.value),
)

const focus = ref(Math.max(activeIndex.value, 0))
let lastWheelAt = 0
let returnTimer: ReturnType<typeof setTimeout> | undefined

const dragging = ref(false)
const drag = {
  pointerId: -1,
  startX: 0,
  startFocus: 0,
  lastX: 0,
  lastTime: 0,
  velocity: 0,
  moved: false,
}

function wrapOffset(value: number): number {
  const count = ringItems.value.length
  const wrapped = ((value % count) + count) % count
  return wrapped > count / 2 ? wrapped - count : wrapped
}

function spinTo(index: number) {
  focus.value += wrapOffset(index - focus.value)
}

function spinToActive() {
  if (activeIndex.value >= 0) {
    spinTo(activeIndex.value)
  }
}

function scheduleReturn() {
  clearTimeout(returnTimer)
  returnTimer = setTimeout(spinToActive, RETURN_TO_ACTIVE_MS)
}

function spin(direction: number) {
  focus.value += direction
  scheduleReturn()
}

function onWheel(event: WheelEvent) {
  const delta = Math.abs(event.deltaY) > Math.abs(event.deltaX) ? event.deltaY : event.deltaX
  if (delta === 0) {
    return
  }
  event.preventDefault()
  const now = performance.now()
  if (now - lastWheelAt < WHEEL_THROTTLE_MS) {
    return
  }
  lastWheelAt = now
  spin(Math.sign(delta))
}

function onPointerDown(event: PointerEvent) {
  if (event.button !== 0) {
    return
  }
  clearTimeout(returnTimer)
  drag.pointerId = event.pointerId
  drag.startX = event.clientX
  drag.startFocus = focus.value
  drag.lastX = event.clientX
  drag.lastTime = performance.now()
  drag.velocity = 0
  drag.moved = false
}

function onPointerMove(event: PointerEvent) {
  if (event.pointerId !== drag.pointerId) {
    return
  }
  const deltaX = event.clientX - drag.startX
  if (!drag.moved) {
    if (Math.abs(deltaX) < DRAG_THRESHOLD_PX) {
      return
    }
    drag.moved = true
    dragging.value = true
    const stage = event.currentTarget as HTMLElement
    stage.setPointerCapture(event.pointerId)
  }
  const now = performance.now()
  drag.velocity = (event.clientX - drag.lastX) / Math.max(now - drag.lastTime, 1)
  drag.lastX = event.clientX
  drag.lastTime = now
  focus.value = drag.startFocus - deltaX / DRAG_PX_PER_STEP
}

function onPointerUp(event: PointerEvent) {
  if (event.pointerId !== drag.pointerId) {
    return
  }
  drag.pointerId = -1
  if (!drag.moved) {
    return
  }
  dragging.value = false
  const momentum = (-drag.velocity * DRAG_MOMENTUM_MS) / DRAG_PX_PER_STEP
  focus.value = Math.round(focus.value + momentum)
  scheduleReturn()
}

function onClickCapture(event: MouseEvent) {
  if (drag.moved) {
    event.preventDefault()
    event.stopPropagation()
    drag.moved = false
  }
}

function isFocused(index: number): boolean {
  return Math.abs(wrapOffset(index - focus.value)) < 0.5
}

function ringStyle(index: number): CSSProperties {
  const offset = wrapOffset(index - focus.value)
  const angle = offset * RING_STEP_DEG
  const radians = (angle * Math.PI) / 180
  const hidden = Math.abs(angle) > RING_VISIBLE_DEG
  const x = RING_RADIUS_PX * Math.sin(radians)
  const z = RING_RADIUS_PX * (Math.cos(radians) - 1)
  const y = -RING_LIFT_PX * (1 - Math.cos(radians))
  return {
    transform: `translateX(-50%) translate3d(${x}px, ${y}px, ${z}px) rotateY(${-angle * RING_TILT_FACTOR}deg)`,
    opacity: hidden ? 0 : Math.max(0.12, Math.cos(radians * 0.85)),
    zIndex: 1000 - Math.round(Math.abs(offset) * 10),
    pointerEvents: hidden ? 'none' : 'auto',
  }
}

watch(activeIndex, spinToActive)

onBeforeUnmount(() => clearTimeout(returnTimer))

async function logout() {
  authStore.logout()
  await router.push({ name: 'login' })
}

const userMenu = ref<InstanceType<typeof Menu> | null>(null)
const userMenuOpen = ref(false)

const themeLabel = computed(() => (themeStore.isDark ? 'Modo claro' : 'Modo oscuro'))
const themeIcon = computed(() => (themeStore.isDark ? 'pi pi-sun' : 'pi pi-moon'))

const userMenuItems = computed<PrimeMenuItem[]>(() => [
  { label: 'Mi perfil', icon: 'pi pi-id-card', command: () => router.push({ name: 'my-profile' }) },
  {
    label: 'Mis pedidos',
    icon: 'pi pi-shopping-bag',
    command: () => router.push({ name: 'my-orders' }),
  },
  { label: themeLabel.value, icon: themeIcon.value, command: themeStore.toggle },
  { separator: true },
  { label: 'Cerrar sesión', icon: 'pi pi-sign-out', class: 'is-danger', command: logout },
])

function toggleUserMenu(event: Event) {
  userMenu.value?.toggle(event)
}
</script>

<template>
  <div class="app-shell">
    <header class="top-bar">
      <span class="fx-aurora fx-aurora-a" aria-hidden="true" />
      <span class="fx-aurora fx-aurora-b" aria-hidden="true" />
      <span class="fx-grid" aria-hidden="true" />
      <span class="fx-beam" aria-hidden="true" />
      <div
        class="relative z-10 mx-auto flex max-w-[1400px] flex-col gap-2 px-4 pt-3 lg:flex-row lg:items-end lg:gap-6 lg:px-8"
      >
        <div class="identity-card">
          <RouterLink :to="{ name: 'home' }" class="brand" aria-label="Ir al inicio">
            <span class="brand-logo">
              <img :src="logo" alt="Thomas Greg & Sons" class="h-7 w-auto" />
            </span>
            <span class="brand-divider" aria-hidden="true" />
            <span class="leading-tight">
              <span class="brand-title">E-commerce</span>
              <span class="brand-subtitle">PRT-209 · Prueba técnica</span>
            </span>
          </RouterLink>
          <span class="identity-separator" aria-hidden="true" />
          <div class="flex items-center gap-1.5">
            <button
              type="button"
              class="user-chip flex-1"
              :class="{ 'is-open': userMenuOpen }"
              aria-haspopup="true"
              aria-controls="user-menu"
              :aria-expanded="userMenuOpen"
              @click="toggleUserMenu"
            >
              <span class="avatar avatar-online">{{ initials }}</span>
              <span class="flex-1 text-left leading-tight">
                <span class="user-greeting">Hola, {{ authStore.user?.userName }}</span>
                <span class="user-hint"><span class="status-dot" />En línea · Mi cuenta</span>
              </span>
              <span class="user-chevron">
                <i class="pi pi-chevron-down" />
              </span>
            </button>
            <NotificationBell />
            <button
              v-tooltip.bottom="themeLabel"
              type="button"
              class="theme-toggle"
              :aria-label="themeLabel"
              @click="themeStore.toggle"
            >
              <i :class="themeIcon" />
            </button>
          </div>
          <Menu
            id="user-menu"
            ref="userMenu"
            :model="userMenuItems"
            popup
            class="user-menu"
            @show="userMenuOpen = true"
            @hide="userMenuOpen = false"
          >
            <template #start>
              <div class="user-menu-header">
                <span class="avatar">{{ initials }}</span>
                <div class="leading-tight">
                  <p class="user-menu-name">{{ authStore.user?.userName }}</p>
                  <p class="user-menu-role">
                    {{ authStore.isAdmin ? 'Administrador' : 'Cliente' }}
                  </p>
                </div>
              </div>
            </template>
          </Menu>
        </div>

        <nav class="ring-nav min-w-0 flex-1" aria-label="Menú principal">
          <div
            class="ring-stage"
            :class="{ 'is-dragging': dragging }"
            @wheel="onWheel"
            @pointerdown="onPointerDown"
            @pointermove="onPointerMove"
            @pointerup="onPointerUp"
            @pointercancel="onPointerUp"
            @click.capture="onClickCapture"
          >
            <span class="ring-floor" aria-hidden="true" />
            <span class="ring-horizon" aria-hidden="true" />
            <span class="ring-pointer" aria-hidden="true" />
            <RouterLink
              v-for="(item, index) in ringItems"
              :key="item.routeName"
              :to="{ name: item.routeName }"
              class="tab"
              :class="{ 'is-focused': isFocused(index) }"
              exact-active-class="is-active"
              draggable="false"
              :style="ringStyle(index)"
              :tabindex="ringStyle(index).pointerEvents === 'none' ? -1 : 0"
            >
              <i :class="item.icon" class="tab-icon" />
              <span class="tab-label">{{ item.label }}</span>
            </RouterLink>
          </div>
        </nav>
      </div>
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
@property --spin {
  syntax: '<angle>';
  inherits: false;
  initial-value: 0deg;
}

.app-shell {
  position: relative;
  min-height: 100vh;
  background:
    radial-gradient(circle at 85% 15%, rgb(140 198 63 / 0.1), transparent 35%),
    radial-gradient(circle at 5% 60%, rgb(45 212 191 / 0.09), transparent 35%),
    radial-gradient(circle at 60% 110%, rgb(45 212 191 / 0.08), transparent 40%),
    radial-gradient(rgb(94 234 212 / 0.09) 1px, transparent 1px) 0 0 / 24px 24px,
    var(--neo-bg);
  background-attachment: fixed;
}

.top-bar {
  position: sticky;
  top: 0;
  z-index: 20;
  overflow: hidden;
  background:
    radial-gradient(ellipse at 50% 120%, rgb(140 198 63 / 0.25), transparent 60%),
    linear-gradient(180deg, #000f08, #00261a 55%, #003a22);
  box-shadow:
    0 18px 40px -20px rgb(0 20 10 / 0.9),
    0 1px 0 rgb(140 198 63 / 0.25);
}

.fx-aurora {
  position: absolute;
  width: 32rem;
  height: 32rem;
  border-radius: 9999px;
  filter: blur(70px);
  opacity: 0.45;
  pointer-events: none;
}

.fx-aurora-a {
  top: -22rem;
  left: -6rem;
  background: radial-gradient(circle, #2dd4bf, transparent 65%);
  animation: aurora-drift 18s ease-in-out infinite alternate;
}

.fx-aurora-b {
  top: -20rem;
  right: -8rem;
  background: radial-gradient(circle, #8cc63f, transparent 65%);
  animation: aurora-drift 22s ease-in-out infinite alternate-reverse;
}

.fx-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgb(140 198 63 / 0.07) 1px, transparent 1px),
    linear-gradient(90deg, rgb(140 198 63 / 0.07) 1px, transparent 1px);
  background-size: 36px 36px;
  mask-image: linear-gradient(180deg, transparent, #000 40%, #000 70%, transparent);
  pointer-events: none;
}

.fx-beam {
  position: absolute;
  right: 0;
  bottom: 0;
  left: 0;
  height: 2px;
  background: linear-gradient(
    90deg,
    transparent,
    #2dd4bf 20%,
    #8cc63f 50%,
    #2dd4bf 80%,
    transparent
  );
  background-size: 200% 100%;
  box-shadow: 0 0 12px rgb(140 198 63 / 0.8);
  animation: beam-flow 6s linear infinite;
  pointer-events: none;
}

.identity-card {
  position: relative;
  display: inline-flex;
  flex-shrink: 0;
  flex-direction: column;
  align-self: flex-start;
  gap: 0.375rem;
  border-radius: 1rem;
  background: linear-gradient(145deg, rgb(255 255 255 / 0.09), rgb(255 255 255 / 0.02));
  padding: 0.5rem;
  box-shadow:
    inset 0 1px 0 rgb(255 255 255 / 0.12),
    0 0 30px -10px rgb(45 212 191 / 0.35),
    0 12px 32px -16px rgb(0 0 0 / 0.7);
  backdrop-filter: blur(14px) saturate(140%);
}

.identity-card::before {
  position: absolute;
  inset: 0;
  border: 1px solid transparent;
  border-radius: inherit;
  background: conic-gradient(
      from var(--spin),
      transparent 0deg,
      #2dd4bf 60deg,
      #8cc63f 120deg,
      transparent 180deg,
      transparent 360deg
    )
    border-box;
  content: '';
  mask:
    linear-gradient(#000 0 0) padding-box exclude,
    linear-gradient(#000 0 0) border-box;
  animation: border-spin 6s linear infinite;
  pointer-events: none;
}

@media (width >= 64rem) {
  .identity-card {
    align-self: flex-end;
    margin-bottom: 0.625rem;
  }
}

.brand {
  display: flex;
  align-items: center;
  gap: 0.625rem;
  padding-right: 0.375rem;
}

.brand-logo {
  display: flex;
  align-items: center;
  border-radius: 0.5rem;
  background: #ffffff;
  padding: 0.25rem 0.5rem;
  box-shadow:
    0 0 0 1px rgb(140 198 63 / 0.6),
    0 0 18px -2px rgb(140 198 63 / 0.55);
}

.brand-divider {
  width: 1px;
  height: 1.75rem;
  background: linear-gradient(180deg, transparent, #2dd4bf, transparent);
  box-shadow: 0 0 8px rgb(45 212 191 / 0.8);
}

.brand-title {
  display: block;
  background: linear-gradient(90deg, #ffffff, #d9f5b5 60%, #8cc63f);
  background-clip: text;
  color: transparent;
  font-size: 0.95rem;
  font-weight: 800;
  letter-spacing: 0.02em;
}

.brand-subtitle {
  display: block;
  color: #5eead4;
  font-family: ui-monospace, 'Cascadia Code', 'JetBrains Mono', Consolas, monospace;
  font-size: 0.6rem;
  font-weight: 500;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.identity-separator {
  height: 1px;
  background: linear-gradient(90deg, transparent, rgb(94 234 212 / 0.45), transparent);
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  border: 1px solid rgb(255 255 255 / 0.06);
  border-radius: 0.625rem;
  background: rgb(0 0 0 / 0.25);
  padding: 0.25rem 0.375rem 0.25rem 0.25rem;
  cursor: pointer;
  transition:
    background-color 0.25s ease,
    border-color 0.25s ease,
    box-shadow 0.25s ease,
    transform 0.25s ease;
}

.user-chip:hover,
.user-chip.is-open {
  border-color: rgb(94 234 212 / 0.55);
  background: rgb(45 212 191 / 0.1);
  box-shadow: 0 0 16px -4px rgb(45 212 191 / 0.6);
}

.user-chip:active {
  transform: scale(0.98);
}

.user-chip:focus-visible {
  outline: 2px solid #5eead4;
  outline-offset: 2px;
}

.user-greeting {
  display: block;
  color: #ffffff;
  font-size: 0.78rem;
  font-weight: 600;
}

.user-hint {
  display: flex;
  align-items: center;
  gap: 0.3rem;
  color: rgb(255 255 255 / 0.55);
  font-family: ui-monospace, 'Cascadia Code', 'JetBrains Mono', Consolas, monospace;
  font-size: 0.58rem;
  letter-spacing: 0.06em;
  text-transform: uppercase;
}

.status-dot {
  width: 0.4rem;
  height: 0.4rem;
  border-radius: 9999px;
  background: #4ade80;
  box-shadow: 0 0 6px #4ade80;
  animation: status-pulse 2s ease-in-out infinite;
}

.user-chevron {
  display: flex;
  width: 1.4rem;
  height: 1.4rem;
  align-items: center;
  justify-content: center;
  border: 1px solid rgb(94 234 212 / 0.3);
  border-radius: 9999px;
  color: #5eead4;
  font-size: 0.6rem;
  transition:
    rotate 0.35s cubic-bezier(0.22, 1, 0.36, 1),
    background-color 0.25s ease,
    color 0.25s ease;
}

.user-chip.is-open .user-chevron {
  border-color: transparent;
  background: linear-gradient(135deg, #5eead4, #8cc63f);
  color: #00241a;
  rotate: 180deg;
}

.avatar {
  position: relative;
  display: flex;
  width: 1.9rem;
  height: 1.9rem;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  border-radius: 9999px;
  background: linear-gradient(135deg, #5eead4, #8cc63f);
  box-shadow:
    0 0 0 2px #00261a,
    0 0 0 3px rgb(94 234 212 / 0.6),
    0 0 14px rgb(94 234 212 / 0.5);
  color: #00241a;
  font-size: 0.68rem;
  font-weight: 800;
  letter-spacing: 0.03em;
}

.ring-nav {
  position: relative;
}

.ring-stage {
  position: relative;
  height: 6rem;
  overflow: hidden;
  perspective: 900px;
  perspective-origin: 50% 0%;
  cursor: grab;
  touch-action: pan-y;
  user-select: none;
  mask-image: linear-gradient(90deg, transparent 0, #000 15%, #000 85%, transparent 100%);
}

.ring-stage.is-dragging {
  cursor: grabbing;
}

.ring-stage.is-dragging .tab {
  transition:
    scale 0.3s ease,
    background-color 0.3s ease,
    color 0.3s ease,
    box-shadow 0.4s ease;
}

.ring-floor {
  position: absolute;
  right: -50%;
  bottom: -1rem;
  left: -50%;
  height: 5rem;
  background-image:
    linear-gradient(rgb(94 234 212 / 0.35) 1px, transparent 1px),
    linear-gradient(90deg, rgb(94 234 212 / 0.35) 1px, transparent 1px);
  background-size: 40px 20px;
  mask-image: linear-gradient(180deg, transparent, #000 70%);
  transform: perspective(220px) rotateX(55deg);
  transform-origin: center bottom;
  animation: floor-scroll 3s linear infinite;
  pointer-events: none;
}

.ring-horizon {
  position: absolute;
  right: 10%;
  bottom: 0;
  left: 10%;
  height: 3rem;
  background: radial-gradient(ellipse at 50% 100%, rgb(94 234 212 / 0.4), transparent 70%);
  animation: horizon-breathe 4s ease-in-out infinite;
  pointer-events: none;
}

.ring-pointer {
  position: absolute;
  top: 0.2rem;
  left: 50%;
  z-index: 200;
  width: 0.6rem;
  height: 0.6rem;
  border: 2px solid #5eead4;
  background: #00261a;
  box-shadow:
    0 0 10px #5eead4,
    inset 0 0 4px #5eead4;
  rotate: 45deg;
  translate: -50% 0;
  animation: pointer-float 2.4s ease-in-out infinite;
}

.tab {
  position: absolute;
  bottom: 0;
  left: 50%;
  display: flex;
  width: 7.5rem;
  height: 4.6rem;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0.3rem;
  overflow: hidden;
  border: 1px solid rgb(94 234 212 / 0.22);
  border-bottom: none;
  border-radius: 0.75rem 0.75rem 0 0;
  background: linear-gradient(180deg, rgb(94 234 212 / 0.1), transparent 45%), rgb(0 26 16 / 0.82);
  color: rgb(255 255 255 / 0.75);
  backdrop-filter: blur(6px);
  backface-visibility: hidden;
  transform-origin: center bottom;
  transition:
    transform 0.75s cubic-bezier(0.22, 1, 0.36, 1),
    opacity 0.6s ease,
    scale 0.3s ease,
    background-color 0.3s ease,
    border-color 0.3s ease,
    color 0.3s ease,
    box-shadow 0.4s ease;
}

.tab::before {
  position: absolute;
  top: 0;
  left: 50%;
  width: 0;
  height: 2px;
  background: linear-gradient(90deg, transparent, #5eead4, transparent);
  box-shadow: 0 0 8px #5eead4;
  content: '';
  translate: -50% 0;
  transition: width 0.35s ease;
}

.tab:hover::before {
  width: 80%;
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
    rgb(94 234 212 / 0.1) 30%,
    rgb(255 255 255 / 0.5) 50%,
    rgb(94 234 212 / 0.1) 70%,
    transparent
  );
  content: '';
  pointer-events: none;
  rotate: 20deg;
}

.tab:hover {
  border-color: rgb(94 234 212 / 0.5);
  color: #ffffff;
  box-shadow: 0 -6px 22px -8px rgb(94 234 212 / 0.6);
  scale: 1.05;
}

.tab:hover::after {
  animation: tab-flash 0.8s ease-out;
}

.tab:focus-visible {
  outline: 2px solid #5eead4;
  outline-offset: -2px;
}

.tab.is-focused:not(.is-active) {
  border-color: rgb(94 234 212 / 0.75);
  box-shadow: 0 0 20px -4px rgb(94 234 212 / 0.6);
  color: #ffffff;
}

.tab.is-active {
  border-color: rgb(217 245 181 / 0.9);
  background:
    linear-gradient(180deg, rgb(255 255 255 / 0.35), transparent 50%),
    linear-gradient(160deg, #a3e05a, #4fb36b 60%, #22a58f);
  box-shadow:
    0 -10px 30px -4px rgb(140 198 63 / 0.85),
    inset 0 1px 0 rgb(255 255 255 / 0.6);
  color: #00241a;
}

.tab.is-active::before {
  width: 100%;
  background: linear-gradient(90deg, transparent, #ffffff, transparent);
  box-shadow: 0 0 10px #ffffff;
}

.tab.is-active::after {
  animation: tab-flash-idle 4s ease-in-out infinite;
}

.tab-icon {
  font-size: 1.2rem;
  transition:
    translate 0.35s cubic-bezier(0.22, 1, 0.36, 1),
    filter 0.35s ease;
}

.tab:hover .tab-icon {
  filter: drop-shadow(0 0 6px rgb(94 234 212 / 0.9));
  translate: 0 -2px;
}

.tab.is-active .tab-icon {
  animation: ring-pop 0.6s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.tab-label {
  font-size: 0.72rem;
  font-weight: 600;
  letter-spacing: 0.04em;
  white-space: nowrap;
}

.page-tabs {
  --p-tabs-tablist-background: transparent;
  --p-tabs-tab-active-color: var(--neo-accent);
  --p-tabs-tab-hover-color: var(--neo-cyan);
  --p-tabs-tablist-border-color: var(--neo-border);
  --p-tabs-active-bar-background: linear-gradient(90deg, #2dd4bf, #8cc63f);
  --p-tabs-active-bar-height: 3px;
  margin-bottom: 1.5rem;
}

.page-tabs :deep(.p-tabs-active-bar) {
  border-radius: 9999px;
  box-shadow: 0 0 10px rgb(45 212 191 / 0.6);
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

@keyframes ring-pop {
  from {
    scale: 0.6;
  }
  to {
    scale: 1;
  }
}

@keyframes tab-flash {
  from {
    left: -80%;
  }
  to {
    left: 130%;
  }
}

@keyframes tab-flash-idle {
  0% {
    left: -80%;
  }
  35%,
  100% {
    left: 130%;
  }
}

@keyframes border-spin {
  to {
    --spin: 360deg;
  }
}

@keyframes aurora-drift {
  from {
    translate: 0 0;
  }
  to {
    translate: 8rem 3rem;
  }
}

@keyframes beam-flow {
  from {
    background-position: 0% 0;
  }
  to {
    background-position: 200% 0;
  }
}

@keyframes floor-scroll {
  from {
    background-position: 0 0;
  }
  to {
    background-position: 0 20px;
  }
}

@keyframes horizon-breathe {
  0%,
  100% {
    opacity: 0.7;
  }
  50% {
    opacity: 1;
  }
}

@keyframes pointer-float {
  0%,
  100% {
    translate: -50% 0;
  }
  50% {
    translate: -50% 3px;
  }
}

@keyframes status-pulse {
  0%,
  100% {
    opacity: 1;
  }
  50% {
    opacity: 0.35;
  }
}

.theme-toggle {
  display: flex;
  width: 2.1rem;
  height: 2.1rem;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  border: 1px solid rgb(94 234 212 / 0.3);
  border-radius: 0.625rem;
  background: rgb(0 0 0 / 0.25);
  color: #5eead4;
  cursor: pointer;
  font-size: 0.85rem;
  transition:
    background-color 0.25s ease,
    border-color 0.25s ease,
    color 0.25s ease,
    rotate 0.5s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.theme-toggle:hover {
  border-color: rgb(94 234 212 / 0.6);
  background: rgb(45 212 191 / 0.12);
  rotate: 25deg;
}

.theme-toggle:focus-visible {
  outline: 2px solid #5eead4;
  outline-offset: 2px;
}

html:not(.app-dark) .app-shell {
  background:
    radial-gradient(circle at 85% 10%, rgb(140 198 63 / 0.08), transparent 40%), var(--p-surface-50);
}

html:not(.app-dark) .top-bar {
  background:
    linear-gradient(100deg, #00241399, transparent 70%), linear-gradient(180deg, #00321a, #004f28);
  box-shadow: 0 10px 30px -15px rgb(0 36 19 / 0.6);
}

html:not(.app-dark) .fx-aurora,
html:not(.app-dark) .fx-grid,
html:not(.app-dark) .ring-floor,
html:not(.app-dark) .identity-card::before {
  display: none;
}

html:not(.app-dark) .fx-beam {
  height: 3px;
  background: #8cc63f;
  box-shadow: none;
  animation: none;
}

html:not(.app-dark) .identity-card {
  border: 1px solid rgb(255 255 255 / 0.14);
  background: rgb(255 255 255 / 0.06);
  box-shadow: 0 10px 24px -16px rgb(0 0 0 / 0.6);
  backdrop-filter: none;
}

html:not(.app-dark) .brand-logo {
  box-shadow: 0 2px 8px -2px rgb(0 0 0 / 0.35);
}

html:not(.app-dark) .brand-divider {
  background: rgb(255 255 255 / 0.3);
  box-shadow: none;
}

html:not(.app-dark) .brand-title {
  background: none;
  color: #ffffff;
}

html:not(.app-dark) .brand-subtitle {
  color: rgb(255 255 255 / 0.65);
  font-family: inherit;
  letter-spacing: 0.02em;
  text-transform: none;
}

html:not(.app-dark) .identity-separator {
  background: rgb(255 255 255 / 0.14);
}

html:not(.app-dark) .user-chip:hover,
html:not(.app-dark) .user-chip.is-open {
  border-color: rgb(140 198 63 / 0.5);
  background: rgb(140 198 63 / 0.14);
  box-shadow: none;
}

html:not(.app-dark) .user-hint {
  font-family: inherit;
  letter-spacing: 0;
  text-transform: none;
}

html:not(.app-dark) .user-chevron,
html:not(.app-dark) .theme-toggle {
  border-color: rgb(255 255 255 / 0.2);
  color: rgb(255 255 255 / 0.85);
}

html:not(.app-dark) .theme-toggle:hover {
  border-color: rgb(140 198 63 / 0.5);
  background: rgb(140 198 63 / 0.14);
}

html:not(.app-dark) .user-chip.is-open .user-chevron {
  background: #8cc63f;
}

html:not(.app-dark) .avatar {
  background: #8cc63f;
  box-shadow: 0 0 0 2px rgb(255 255 255 / 0.25);
}

html:not(.app-dark) .ring-horizon {
  background: radial-gradient(ellipse at 50% 100%, rgb(140 198 63 / 0.35), transparent 70%);
  animation: none;
}

html:not(.app-dark) .ring-pointer {
  border-color: #8cc63f;
  background: #8cc63f;
  box-shadow: none;
  animation: none;
}

html:not(.app-dark) .tab {
  border-color: rgb(255 255 255 / 0.18);
  border-radius: 0;
  background: rgb(0 50 26 / 0.92);
  backdrop-filter: none;
}

html:not(.app-dark) .tab::before {
  background: #8cc63f;
  box-shadow: none;
}

html:not(.app-dark) .tab:hover {
  border-color: rgb(140 198 63 / 0.6);
  box-shadow: 0 -6px 18px -8px rgb(140 198 63 / 0.6);
}

html:not(.app-dark) .tab:hover .tab-icon {
  filter: none;
}

html:not(.app-dark) .tab.is-focused:not(.is-active) {
  border-color: rgb(140 198 63 / 0.8);
  box-shadow: 0 0 18px -4px rgb(140 198 63 / 0.6);
}

html:not(.app-dark) .tab.is-active {
  border-color: transparent;
  background: linear-gradient(180deg, #8cc63f, #5fa83a);
  box-shadow: 0 -8px 26px -4px rgb(140 198 63 / 0.8);
}

html:not(.app-dark) .tab.is-active::before {
  background: #ffffff;
  box-shadow: none;
}

html:not(.app-dark) .tab.is-active::after {
  animation: none;
}

html:not(.app-dark) .page-tabs {
  --p-tabs-active-bar-background: var(--p-primary-700);
}

html:not(.app-dark) .page-tabs :deep(.p-tabs-active-bar) {
  box-shadow: none;
}

@media (prefers-reduced-motion: reduce) {
  .tab {
    transition: none;
  }

  .tab:hover::after,
  .tab.is-active::after,
  .tab.is-active .tab-icon,
  .identity-card::before,
  .fx-aurora,
  .fx-beam,
  .ring-floor,
  .ring-horizon,
  .ring-pointer,
  .status-dot {
    animation: none;
  }
}
</style>

<style>
.user-menu.p-menu {
  min-width: 16rem;
  overflow: hidden;
  border: 1px solid rgb(94 234 212 / 0.3);
  border-radius: 1rem;
  background: rgb(0 20 12 / 0.92);
  padding: 0 0 0.375rem;
  box-shadow:
    0 0 30px -8px rgb(45 212 191 / 0.45),
    0 24px 50px -20px rgb(0 0 0 / 0.8);
  backdrop-filter: blur(16px) saturate(150%);
}

.user-menu .user-menu-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 0.375rem;
  border-bottom: 1px solid rgb(94 234 212 / 0.2);
  background:
    radial-gradient(circle at 0% 0%, rgb(45 212 191 / 0.3), transparent 60%),
    radial-gradient(circle at 100% 100%, rgb(140 198 63 / 0.25), transparent 60%);
  padding: 1rem;
}

.user-menu .user-menu-header .avatar {
  display: flex;
  width: 2.5rem;
  height: 2.5rem;
  align-items: center;
  justify-content: center;
  border-radius: 9999px;
  background: linear-gradient(135deg, #5eead4, #8cc63f);
  box-shadow:
    0 0 0 2px #00140c,
    0 0 0 3px rgb(94 234 212 / 0.6),
    0 0 16px rgb(94 234 212 / 0.5);
  color: #00241a;
  font-size: 0.8rem;
  font-weight: 800;
}

.user-menu .user-menu-name {
  color: #ffffff;
  font-size: 0.9rem;
  font-weight: 600;
}

.user-menu .user-menu-role {
  display: inline-block;
  margin-top: 0.25rem;
  border: 1px solid rgb(94 234 212 / 0.4);
  border-radius: 9999px;
  padding: 0.05rem 0.5rem;
  color: #5eead4;
  font-family: ui-monospace, 'Cascadia Code', 'JetBrains Mono', Consolas, monospace;
  font-size: 0.6rem;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.user-menu .p-menu-separator {
  border-color: rgb(94 234 212 / 0.15);
}

.user-menu .p-menu-item-link {
  margin: 0 0.375rem;
  border-radius: 0.625rem;
}

.user-menu .p-menu-item-label,
.user-menu .p-menu-item-icon {
  color: rgb(255 255 255 / 0.85);
}

.user-menu .p-menu-item .p-menu-item-content {
  background: transparent;
}

.user-menu .p-menu-item.p-focus > .p-menu-item-content {
  background: rgb(45 212 191 / 0.14);
}

.user-menu .p-menu-item:not(.is-danger) .p-menu-item-link:hover {
  background: rgb(45 212 191 / 0.14);
  box-shadow: inset 2px 0 0 #5eead4;
}

.user-menu .p-menu-item:not(.is-danger) .p-menu-item-link:hover .p-menu-item-icon {
  color: #5eead4;
}

.user-menu .is-danger .p-menu-item-label,
.user-menu .is-danger .p-menu-item-icon {
  color: #f87171;
}

.user-menu .is-danger .p-menu-item-link:hover {
  background: rgb(248 113 113 / 0.12);
  box-shadow: inset 2px 0 0 #f87171;
}

html:not(.app-dark) .user-menu.p-menu {
  border: none;
  background: #ffffff;
  box-shadow: 0 20px 45px -18px rgb(0 36 19 / 0.45);
  backdrop-filter: none;
}

html:not(.app-dark) .user-menu .user-menu-header {
  border-bottom: none;
  background: linear-gradient(120deg, #00321a, #005a2e);
}

html:not(.app-dark) .user-menu .user-menu-header .avatar {
  background: #8cc63f;
  box-shadow: 0 0 0 2px rgb(255 255 255 / 0.25);
}

html:not(.app-dark) .user-menu .user-menu-role {
  border-color: transparent;
  background: rgb(140 198 63 / 0.2);
  color: #b9e08a;
  font-family: inherit;
  letter-spacing: 0.02em;
  text-transform: none;
}

html:not(.app-dark) .user-menu .p-menu-separator {
  border-color: var(--p-surface-200);
}

html:not(.app-dark) .user-menu .p-menu-item-label,
html:not(.app-dark) .user-menu .p-menu-item-icon {
  color: var(--p-surface-700);
}

html:not(.app-dark) .user-menu .p-menu-item.p-focus > .p-menu-item-content,
html:not(.app-dark) .user-menu .p-menu-item:not(.is-danger) .p-menu-item-link:hover {
  background: rgb(140 198 63 / 0.14);
  box-shadow: none;
}

html:not(.app-dark)
  .user-menu
  .p-menu-item:not(.is-danger)
  .p-menu-item-link:hover
  .p-menu-item-icon {
  color: var(--p-primary-700);
}

html:not(.app-dark) .user-menu .is-danger .p-menu-item-label,
html:not(.app-dark) .user-menu .is-danger .p-menu-item-icon {
  color: var(--p-red-600);
}

html:not(.app-dark) .user-menu .is-danger .p-menu-item-link:hover {
  background: var(--p-red-50);
  box-shadow: none;
}
</style>
