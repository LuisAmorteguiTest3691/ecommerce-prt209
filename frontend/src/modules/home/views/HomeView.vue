<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink } from 'vue-router'

import { useAuthStore } from '@/modules/auth/store/auth.store'
import { menuSections } from '@/modules/common/layout/menu'

const authStore = useAuthStore()

const tiles = computed(() =>
  menuSections
    .filter((section) => !section.adminOnly || authStore.isAdmin)
    .flatMap((section) => section.items.map((item) => ({ ...item, section: section.title })))
    .filter((item) => item.routeName !== 'home'),
)
</script>

<template>
  <p class="mb-6 text-surface-600">
    Hola, <strong class="text-surface-800">{{ authStore.user?.userName }}</strong
    >. Elige a dónde quieres ir.
  </p>

  <div class="grid grid-cols-2 gap-4 md:grid-cols-3 xl:grid-cols-5">
    <RouterLink
      v-for="tile in tiles"
      :key="tile.routeName"
      :to="{ name: tile.routeName }"
      class="tile"
    >
      <span class="tile-section">{{ tile.section }}</span>
      <span class="tile-title">{{ tile.label }}</span>
      <span class="tile-ring">
        <i :class="tile.icon" />
      </span>
      <span class="tile-footer">
        <i class="pi pi-angle-right" />
        Abrir
      </span>
    </RouterLink>
  </div>
</template>

<style scoped>
.tile {
  position: relative;
  display: flex;
  min-height: 15rem;
  flex-direction: column;
  align-items: center;
  overflow: hidden;
  padding: 1rem 0.75rem 0.85rem;
  border: 1px solid rgb(255 255 255 / 0.25);
  background:
    radial-gradient(circle at 50% 55%, rgb(140 198 63 / 0.18), transparent 60%),
    linear-gradient(160deg, #004f28, #00321a);
  box-shadow: 0 12px 24px -14px rgb(0 36 19 / 0.7);
  color: #ffffff;
  text-align: center;
  transition:
    translate 0.25s ease,
    box-shadow 0.25s ease;
}

.tile::before {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, #8cc63f, #5fa83a);
  content: '';
  opacity: 0;
  transition: opacity 0.3s ease;
}

.tile::after {
  position: absolute;
  inset: 6px;
  border: 1px solid rgb(255 255 255 / 0.12);
  content: '';
  pointer-events: none;
}

.tile > * {
  position: relative;
}

.tile:hover {
  translate: 0 -4px;
  box-shadow: 0 18px 30px -12px rgb(95 168 58 / 0.7);
}

.tile:hover::before {
  opacity: 1;
}

.tile-section {
  font-family: var(--font-display);
  font-size: 0.65rem;
  letter-spacing: 0.2em;
  opacity: 0.7;
  text-transform: uppercase;
}

.tile-title {
  margin-top: 0.15rem;
  font-family: var(--font-display);
  font-size: 1rem;
  font-weight: 700;
}

.tile-ring {
  display: flex;
  width: 5.5rem;
  height: 5.5rem;
  align-items: center;
  justify-content: center;
  margin: auto 0;
  border: 2px solid rgb(255 255 255 / 0.85);
  border-radius: 9999px;
  box-shadow:
    0 0 0 6px rgb(255 255 255 / 0.08),
    inset 0 0 18px rgb(255 255 255 / 0.12);
  transition: scale 0.3s ease;
}

.tile-ring i {
  font-size: 2rem;
}

.tile:hover .tile-ring {
  scale: 1.08;
}

.tile-footer {
  display: flex;
  align-items: center;
  gap: 0.25rem;
  font-size: 0.75rem;
  font-weight: 600;
  opacity: 0.85;
}

.tile:hover,
.tile:hover .tile-section,
.tile:hover .tile-footer {
  color: #00241a;
  opacity: 1;
}

.tile:hover .tile-ring {
  border-color: #00241a;
}
</style>
