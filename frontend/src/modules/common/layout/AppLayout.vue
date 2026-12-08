<script setup lang="ts">
import Button from 'primevue/button'
import Tab from 'primevue/tab'
import TabList from 'primevue/tablist'
import Tabs from 'primevue/tabs'
import { computed, onBeforeUnmount, ref, watch, type CSSProperties } from 'vue'
import { RouterLink, RouterView, useRoute, useRouter } from 'vue-router'

import logo from '@/assets/images/thomas-greg-logo.png'
import { useAuthStore } from '@/modules/auth/store/auth.store'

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

      <nav class="ring-nav mx-auto max-w-[1400px] px-4 lg:px-8" aria-label="Menú principal">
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

.ring-nav {
  position: relative;
}

.ring-stage {
  position: relative;
  height: 6rem;
  margin-top: 0.5rem;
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

.ring-horizon {
  position: absolute;
  right: 10%;
  bottom: 0;
  left: 10%;
  height: 2.5rem;
  background: radial-gradient(ellipse at 50% 100%, rgb(140 198 63 / 0.35), transparent 70%);
  pointer-events: none;
}

.ring-pointer {
  position: absolute;
  top: 0.15rem;
  left: 50%;
  z-index: 200;
  width: 0;
  height: 0;
  border-top: 0.55rem solid #8cc63f;
  border-right: 0.5rem solid transparent;
  border-left: 0.5rem solid transparent;
  filter: drop-shadow(0 0 6px rgb(140 198 63 / 0.9));
  translate: -50% 0;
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
  border: 1px solid rgb(255 255 255 / 0.18);
  border-bottom: none;
  background: rgb(0 50 26 / 0.92);
  color: rgb(255 255 255 / 0.8);
  backface-visibility: hidden;
  transform-origin: center bottom;
  transition:
    transform 0.75s cubic-bezier(0.22, 1, 0.36, 1),
    opacity 0.6s ease,
    scale 0.3s ease,
    background-color 0.3s ease,
    color 0.3s ease,
    box-shadow 0.4s ease;
}

.tab::before {
  position: absolute;
  top: 0;
  left: 0;
  width: 3px;
  height: 0;
  background: #8cc63f;
  content: '';
  transition: height 0.25s ease;
}

.tab:hover::before {
  height: 40%;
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
  background-color: rgb(0 79 40 / 0.95);
  color: #ffffff;
  scale: 1.05;
}

.tab:hover::after {
  animation: tab-flash 0.8s ease-out;
}

.tab:focus-visible {
  outline: 2px solid #8cc63f;
  outline-offset: -2px;
}

.tab.is-focused:not(.is-active) {
  border-color: rgb(140 198 63 / 0.8);
  box-shadow: 0 0 18px -4px rgb(140 198 63 / 0.6);
  color: #ffffff;
}

.tab.is-active {
  border-color: transparent;
  background: linear-gradient(180deg, #8cc63f, #5fa83a);
  box-shadow: 0 -8px 26px -4px rgb(140 198 63 / 0.8);
  color: #00241a;
}

.tab.is-active::before {
  height: 100%;
  background: #ffffff;
}

.tab-icon {
  font-size: 1.2rem;
  transition: translate 0.35s cubic-bezier(0.22, 1, 0.36, 1);
}

.tab:hover .tab-icon {
  translate: 0 -2px;
}

.tab.is-active .tab-icon {
  animation: ring-pop 0.6s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.tab-label {
  font-size: 0.75rem;
  font-weight: 600;
  letter-spacing: 0.01em;
  white-space: nowrap;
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

@media (prefers-reduced-motion: reduce) {
  .tab {
    transition: none;
  }

  .tab:hover::after,
  .tab.is-active .tab-icon {
    animation: none;
  }
}
</style>
