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
  <p class="mb-6 text-muted-color">
    Hola, <strong class="text-color">{{ authStore.user?.userName }}</strong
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
  border: 1px solid rgb(94 234 212 / 0.2);
  border-radius: 1rem;
  background:
    radial-gradient(circle at 50% 55%, rgb(94 234 212 / 0.14), transparent 60%),
    linear-gradient(160deg, rgb(12 40 27 / 0.85), rgb(3 12 8 / 0.92));
  box-shadow:
    inset 0 1px 0 rgb(255 255 255 / 0.06),
    0 14px 30px -18px rgb(0 0 0 / 0.9);
  color: #ffffff;
  text-align: center;
  backdrop-filter: blur(10px);
  transition:
    translate 0.3s cubic-bezier(0.22, 1, 0.36, 1),
    border-color 0.3s ease,
    box-shadow 0.3s ease;
}

.tile::before {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(rgb(94 234 212 / 0.08) 1px, transparent 1px) 0 0 / 100% 18px,
    radial-gradient(circle at 50% 0%, rgb(140 198 63 / 0.25), transparent 60%);
  content: '';
  opacity: 0;
  transition: opacity 0.3s ease;
}

.tile::after {
  position: absolute;
  top: -40%;
  left: 0;
  width: 100%;
  height: 40%;
  background: linear-gradient(180deg, transparent, rgb(94 234 212 / 0.25), transparent);
  content: '';
  pointer-events: none;
}

.tile > * {
  position: relative;
}

.tile:hover {
  border-color: rgb(94 234 212 / 0.65);
  box-shadow:
    0 0 0 1px rgb(94 234 212 / 0.25),
    0 0 36px -8px rgb(45 212 191 / 0.55),
    0 20px 34px -16px rgb(0 0 0 / 0.9);
  translate: 0 -6px;
}

.tile:hover::before {
  opacity: 1;
}

.tile:hover::after {
  animation: tile-scan 1.1s ease-out;
}

.tile-section {
  color: var(--neo-cyan);
  font-family: var(--neo-mono);
  font-size: 0.6rem;
  letter-spacing: 0.16em;
  opacity: 0.8;
  text-transform: uppercase;
}

.tile-title {
  margin-top: 0.15rem;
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
  border: 1px solid rgb(94 234 212 / 0.6);
  border-radius: 9999px;
  background: radial-gradient(circle, rgb(94 234 212 / 0.12), transparent 70%);
  box-shadow:
    0 0 0 6px rgb(94 234 212 / 0.05),
    0 0 0 12px rgb(94 234 212 / 0.03),
    0 0 24px -4px rgb(94 234 212 / 0.5),
    inset 0 0 18px rgb(94 234 212 / 0.18);
  color: #d9f5b5;
  transition:
    scale 0.35s cubic-bezier(0.34, 1.56, 0.64, 1),
    box-shadow 0.3s ease,
    color 0.3s ease;
}

.tile-ring i {
  font-size: 2rem;
}

.tile:hover .tile-ring {
  border-color: var(--neo-accent);
  box-shadow:
    0 0 0 6px rgb(140 198 63 / 0.1),
    0 0 0 12px rgb(140 198 63 / 0.05),
    0 0 34px -2px rgb(140 198 63 / 0.75),
    inset 0 0 22px rgb(140 198 63 / 0.3);
  color: #ffffff;
  scale: 1.1;
}

.tile:hover .tile-ring i {
  filter: drop-shadow(0 0 8px rgb(140 198 63 / 0.9));
}

.tile-footer {
  display: flex;
  align-items: center;
  gap: 0.25rem;
  color: rgb(255 255 255 / 0.7);
  font-family: var(--neo-mono);
  font-size: 0.65rem;
  font-weight: 600;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  transition: color 0.3s ease;
}

.tile:hover .tile-footer {
  color: var(--neo-accent);
}

html:not(.app-dark) .tile {
  border-color: rgb(255 255 255 / 0.25);
  border-radius: 0;
  background:
    radial-gradient(circle at 50% 55%, rgb(140 198 63 / 0.18), transparent 60%),
    linear-gradient(160deg, #004f28, #00321a);
  box-shadow: 0 12px 24px -14px rgb(0 36 19 / 0.7);
  backdrop-filter: none;
}

html:not(.app-dark) .tile::before {
  background: linear-gradient(180deg, #8cc63f, #5fa83a);
}

html:not(.app-dark) .tile::after {
  display: none;
}

html:not(.app-dark) .tile:hover {
  border-color: rgb(255 255 255 / 0.25);
  box-shadow: 0 18px 30px -12px rgb(95 168 58 / 0.7);
  color: #00241a;
}

html:not(.app-dark) .tile-section {
  color: inherit;
  font-family: inherit;
  letter-spacing: 0.08em;
}

html:not(.app-dark) .tile-ring {
  border: 2px solid rgb(255 255 255 / 0.85);
  background: none;
  box-shadow:
    0 0 0 6px rgb(255 255 255 / 0.08),
    inset 0 0 18px rgb(255 255 255 / 0.12);
  color: inherit;
}

html:not(.app-dark) .tile:hover .tile-ring {
  border-color: #00241a;
  box-shadow: 0 0 0 6px rgb(0 36 19 / 0.08);
  color: #00241a;
}

html:not(.app-dark) .tile:hover .tile-ring i {
  filter: none;
}

html:not(.app-dark) .tile-footer {
  color: inherit;
  font-family: inherit;
  letter-spacing: 0;
  text-transform: none;
}

html:not(.app-dark) .tile:hover .tile-footer {
  color: #00241a;
}

@keyframes tile-scan {
  from {
    top: -40%;
  }
  to {
    top: 110%;
  }
}

@media (prefers-reduced-motion: reduce) {
  .tile:hover::after {
    animation: none;
  }
}
</style>
