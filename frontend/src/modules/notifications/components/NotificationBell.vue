<script setup lang="ts">
import Popover from 'primevue/popover'
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'

import { formatDateTime } from '@/modules/common/utils/format'

import { useNotificationsStore } from '../store/notifications.store'
import type { AppNotification, NotificationKind } from '../types/notification.types'

const REFRESH_INTERVAL_MS = 60000

const SECTIONS: { kind: NotificationKind; title: string; icon: string }[] = [
  { kind: 'order', title: 'Pedidos pendientes', icon: 'pi pi-shopping-cart' },
  { kind: 'stock', title: 'Stock bajo', icon: 'pi pi-exclamation-triangle' },
  { kind: 'promotion', title: 'Promociones', icon: 'pi pi-percentage' },
]

const store = useNotificationsStore()
const router = useRouter()

const panel = ref<InstanceType<typeof Popover> | null>(null)
const open = ref(false)
let refreshTimer: ReturnType<typeof setInterval> | undefined

const sections = computed(() =>
  SECTIONS.map((section) => ({
    ...section,
    items: store.items.filter((item) => item.kind === section.kind),
  })).filter((section) => section.items.length > 0),
)

const badge = computed(() => (store.count > 99 ? '99+' : String(store.count)))

function toggle(event: Event) {
  panel.value?.toggle(event)
}

async function openNotification(notification: AppNotification) {
  panel.value?.hide()
  await router.push({ name: notification.routeName })
}

function onShow() {
  open.value = true
  void store.refresh()
}

onMounted(() => {
  void store.refresh()
  refreshTimer = setInterval(() => void store.refresh(), REFRESH_INTERVAL_MS)
})

onBeforeUnmount(() => clearInterval(refreshTimer))
</script>

<template>
  <button
    v-tooltip.bottom="'Notificaciones'"
    type="button"
    class="bell-button"
    :class="{ 'is-open': open, 'has-items': store.count > 0 }"
    aria-haspopup="true"
    aria-controls="notifications-panel"
    :aria-expanded="open"
    :aria-label="`Notificaciones: ${store.count} pendientes`"
    @click="toggle"
  >
    <i class="pi pi-bell bell-icon" />
    <span v-if="store.count > 0" class="bell-badge">{{ badge }}</span>
  </button>

  <Popover
    id="notifications-panel"
    ref="panel"
    class="notifications-panel"
    @show="onShow"
    @hide="open = false"
  >
    <div class="notifications-header">
      <div>
        <p class="notifications-title">Notificaciones</p>
        <p class="notifications-subtitle">
          {{ store.count === 1 ? '1 pendiente' : `${store.count} pendientes` }}
        </p>
      </div>
      <button
        v-tooltip.left="'Actualizar'"
        type="button"
        class="notifications-refresh"
        :class="{ 'is-loading': store.loading }"
        aria-label="Actualizar notificaciones"
        @click="store.refresh"
      >
        <i class="pi pi-refresh" />
      </button>
    </div>

    <div class="notifications-body">
      <div v-if="store.failed" class="notifications-empty">
        <i class="pi pi-wifi" />
        <p>No se pudieron cargar las notificaciones.</p>
      </div>

      <div v-else-if="store.count === 0 && !store.loading" class="notifications-empty">
        <i class="pi pi-check-circle" />
        <p>Estás al día, no tienes pendientes.</p>
      </div>

      <section v-for="section in sections" :key="section.kind" class="notifications-section">
        <p class="notifications-section-title">
          {{ section.title }}
          <span class="notifications-section-count">{{ section.items.length }}</span>
        </p>
        <button
          v-for="item in section.items"
          :key="item.id"
          type="button"
          class="notification-item"
          :class="`is-${item.kind}`"
          @click="openNotification(item)"
        >
          <span class="notification-icon"><i :class="section.icon" /></span>
          <span class="min-w-0 flex-1 text-left">
            <span class="notification-title">{{ item.title }}</span>
            <span class="notification-detail">{{ item.detail }}</span>
            <span v-if="item.date" class="notification-date">
              {{ formatDateTime(item.date) }}
            </span>
          </span>
          <i class="pi pi-angle-right notification-arrow" />
        </button>
      </section>
    </div>
  </Popover>
</template>

<style scoped>
.bell-button {
  position: relative;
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
    border-color 0.25s ease;
}

.bell-button:hover,
.bell-button.is-open {
  border-color: rgb(94 234 212 / 0.6);
  background: rgb(45 212 191 / 0.12);
}

.bell-button:focus-visible {
  outline: 2px solid #5eead4;
  outline-offset: 2px;
}

.bell-button.has-items .bell-icon {
  animation: bell-ring 4s ease-in-out infinite;
  transform-origin: 50% 0;
}

.bell-badge {
  position: absolute;
  top: -0.4rem;
  right: -0.45rem;
  display: flex;
  min-width: 1.1rem;
  height: 1.1rem;
  align-items: center;
  justify-content: center;
  border: 2px solid #00261a;
  border-radius: 9999px;
  background: #ef4444;
  padding: 0 0.25rem;
  color: #ffffff;
  font-size: 0.6rem;
  font-weight: 700;
  box-shadow: 0 0 10px rgb(239 68 68 / 0.7);
}

html:not(.app-dark) .bell-button {
  border-color: rgb(255 255 255 / 0.2);
  color: rgb(255 255 255 / 0.85);
}

html:not(.app-dark) .bell-button:hover,
html:not(.app-dark) .bell-button.is-open {
  border-color: rgb(140 198 63 / 0.5);
  background: rgb(140 198 63 / 0.14);
}

html:not(.app-dark) .bell-badge {
  border-color: #004021;
  box-shadow: none;
}

@keyframes bell-ring {
  0%,
  88%,
  100% {
    rotate: 0deg;
  }
  91% {
    rotate: 14deg;
  }
  94% {
    rotate: -12deg;
  }
  97% {
    rotate: 6deg;
  }
}

@media (prefers-reduced-motion: reduce) {
  .bell-button.has-items .bell-icon {
    animation: none;
  }
}
</style>

<style>
.notifications-panel.p-popover {
  width: min(24rem, calc(100vw - 2rem));
  overflow: hidden;
  border: 1px solid rgb(94 234 212 / 0.3);
  border-radius: 1rem;
  background: rgb(0 20 12 / 0.94);
  box-shadow:
    0 0 30px -8px rgb(45 212 191 / 0.45),
    0 24px 50px -20px rgb(0 0 0 / 0.8);
  backdrop-filter: blur(16px) saturate(150%);
}

.notifications-panel.p-popover::before,
.notifications-panel.p-popover::after {
  display: none;
}

.notifications-panel .p-popover-content {
  padding: 0;
}

.notifications-panel .notifications-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid rgb(94 234 212 / 0.2);
  background:
    radial-gradient(circle at 0% 0%, rgb(45 212 191 / 0.3), transparent 60%),
    radial-gradient(circle at 100% 100%, rgb(140 198 63 / 0.25), transparent 60%);
  padding: 0.875rem 1rem;
}

.notifications-panel .notifications-title {
  color: #ffffff;
  font-size: 0.95rem;
  font-weight: 700;
}

.notifications-panel .notifications-subtitle {
  color: #5eead4;
  font-family: var(--neo-mono);
  font-size: 0.62rem;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.notifications-panel .notifications-refresh {
  display: flex;
  width: 2rem;
  height: 2rem;
  align-items: center;
  justify-content: center;
  border: 1px solid rgb(94 234 212 / 0.3);
  border-radius: 9999px;
  color: #5eead4;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.notifications-panel .notifications-refresh:hover {
  background: rgb(45 212 191 / 0.14);
}

.notifications-panel .notifications-refresh.is-loading i {
  animation: notifications-spin 0.8s linear infinite;
}

.notifications-panel .notifications-body {
  max-height: min(26rem, 60vh);
  overflow-y: auto;
  padding: 0.5rem;
}

.notifications-panel .notifications-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  padding: 2rem 1rem;
  color: rgb(255 255 255 / 0.65);
  font-size: 0.85rem;
  text-align: center;
}

.notifications-panel .notifications-empty i {
  color: #8cc63f;
  font-size: 1.75rem;
}

.notifications-panel .notifications-section + .notifications-section {
  margin-top: 0.5rem;
}

.notifications-panel .notifications-section-title {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.4rem 0.5rem;
  color: rgb(255 255 255 / 0.5);
  font-family: var(--neo-mono);
  font-size: 0.6rem;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.notifications-panel .notifications-section-count {
  border-radius: 9999px;
  background: rgb(94 234 212 / 0.15);
  padding: 0 0.4rem;
  color: #5eead4;
}

.notifications-panel .notification-item {
  --kind: #5eead4;
  display: flex;
  width: 100%;
  align-items: center;
  gap: 0.75rem;
  border-radius: 0.75rem;
  padding: 0.6rem 0.5rem;
  cursor: pointer;
  transition:
    background-color 0.2s ease,
    box-shadow 0.2s ease;
}

.notifications-panel .notification-item.is-order {
  --kind: #fbbf24;
}

.notifications-panel .notification-item.is-stock {
  --kind: #f87171;
}

.notifications-panel .notification-item.is-promotion {
  --kind: #a3e05a;
}

.notifications-panel .notification-item:hover,
.notifications-panel .notification-item:focus-visible {
  background: rgb(45 212 191 / 0.1);
  box-shadow: inset 2px 0 0 var(--kind);
  outline: none;
}

.notifications-panel .notification-icon {
  display: flex;
  width: 2.1rem;
  height: 2.1rem;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  border-radius: 0.625rem;
  background: color-mix(in srgb, var(--kind) 16%, transparent);
  color: var(--kind);
  font-size: 0.9rem;
}

.notifications-panel .notification-title {
  display: block;
  overflow: hidden;
  color: #ffffff;
  font-size: 0.82rem;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notifications-panel .notification-detail {
  display: block;
  color: rgb(255 255 255 / 0.65);
  font-size: 0.74rem;
}

.notifications-panel .notification-date {
  display: block;
  margin-top: 0.1rem;
  color: rgb(255 255 255 / 0.45);
  font-size: 0.68rem;
}

.notifications-panel .notification-arrow {
  color: rgb(255 255 255 / 0.4);
  font-size: 0.8rem;
}

html:not(.app-dark) .notifications-panel.p-popover {
  border: none;
  background: #ffffff;
  box-shadow: 0 20px 45px -18px rgb(0 36 19 / 0.45);
  backdrop-filter: none;
}

html:not(.app-dark) .notifications-panel .notifications-header {
  border-bottom: none;
  background: linear-gradient(120deg, #00321a, #005a2e);
}

html:not(.app-dark) .notifications-panel .notifications-subtitle {
  color: #b9e08a;
  font-family: inherit;
  letter-spacing: 0.02em;
  text-transform: none;
}

html:not(.app-dark) .notifications-panel .notifications-refresh {
  border-color: rgb(255 255 255 / 0.3);
  color: #ffffff;
}

html:not(.app-dark) .notifications-panel .notifications-empty {
  color: var(--p-surface-500);
}

html:not(.app-dark) .notifications-panel .notifications-section-title {
  color: var(--p-surface-500);
  font-family: inherit;
  letter-spacing: 0.06em;
}

html:not(.app-dark) .notifications-panel .notifications-section-count {
  background: var(--p-surface-100);
  color: var(--p-surface-600);
}

html:not(.app-dark) .notifications-panel .notification-item.is-order {
  --kind: #d97706;
}

html:not(.app-dark) .notifications-panel .notification-item.is-stock {
  --kind: #dc2626;
}

html:not(.app-dark) .notifications-panel .notification-item.is-promotion {
  --kind: #006935;
}

html:not(.app-dark) .notifications-panel .notification-item:hover,
html:not(.app-dark) .notifications-panel .notification-item:focus-visible {
  background: var(--p-surface-50);
}

html:not(.app-dark) .notifications-panel .notification-title {
  color: var(--p-surface-800);
}

html:not(.app-dark) .notifications-panel .notification-detail {
  color: var(--p-surface-600);
}

html:not(.app-dark) .notifications-panel .notification-date,
html:not(.app-dark) .notifications-panel .notification-arrow {
  color: var(--p-surface-400);
}

@keyframes notifications-spin {
  to {
    rotate: 360deg;
  }
}
</style>
