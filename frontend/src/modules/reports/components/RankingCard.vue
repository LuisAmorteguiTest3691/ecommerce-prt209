<script setup lang="ts">
import Skeleton from 'primevue/skeleton'
import { computed } from 'vue'

import type { RankingEntry } from '../types/report.types'

const props = defineProps<{
  title: string
  icon: string
  entries: RankingEntry[]
  loading: boolean
  emptyMessage: string
}>()

const maxValue = computed(() => Math.max(...props.entries.map((entry) => entry.value), 1))

function barWidth(entry: RankingEntry): string {
  return `${Math.max((entry.value / maxValue.value) * 100, 4)}%`
}
</script>

<template>
  <article class="ranking">
    <header class="ranking-header">
      <span class="ranking-icon"><i :class="icon" /></span>
      <h2 class="ranking-title">{{ title }}</h2>
    </header>

    <div v-if="loading" class="ranking-list">
      <Skeleton v-for="index in 5" :key="index" height="2.75rem" />
    </div>

    <p v-else-if="entries.length === 0" class="ranking-empty">{{ emptyMessage }}</p>

    <ol v-else class="ranking-list">
      <li v-for="(entry, index) in entries" :key="entry.key" class="ranking-item">
        <span class="ranking-position" :class="{ 'is-top': index === 0 }">{{ index + 1 }}</span>
        <div class="ranking-body">
          <div class="ranking-line">
            <span class="ranking-name">{{ entry.title }}</span>
            <span class="ranking-value">{{ entry.valueLabel }}</span>
          </div>
          <div class="ranking-track">
            <span class="ranking-bar" :style="{ width: barWidth(entry) }" />
          </div>
          <span class="ranking-subtitle">{{ entry.subtitle }}</span>
        </div>
      </li>
    </ol>
  </article>
</template>

<style scoped>
.ranking {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  padding: 1.5rem;
  border-radius: 1rem;
  background: var(--neo-panel);
  box-shadow: var(--neo-panel-shadow);
}

.ranking-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.ranking-icon {
  display: grid;
  width: 2.25rem;
  height: 2.25rem;
  place-items: center;
  border-radius: 0.6rem;
  background: rgb(140 198 63 / 0.18);
  color: var(--neo-accent);
}

.ranking-title {
  color: var(--p-text-color);
  font-size: 1.05rem;
  font-weight: 600;
}

.ranking-empty {
  padding: 2rem 0;
  color: var(--p-text-muted-color);
  text-align: center;
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.ranking-item {
  display: flex;
  align-items: flex-start;
  gap: 0.85rem;
}

.ranking-position {
  display: grid;
  width: 1.75rem;
  height: 1.75rem;
  flex-shrink: 0;
  place-items: center;
  border-radius: 9999px;
  background: var(--neo-panel-soft);
  color: var(--p-text-muted-color);
  font-size: 0.8rem;
  font-weight: 700;
}

.ranking-position.is-top {
  background: #8cc63f;
  color: #00321a;
}

.ranking-body {
  display: flex;
  min-width: 0;
  flex: 1;
  flex-direction: column;
  gap: 0.3rem;
}

.ranking-line {
  display: flex;
  justify-content: space-between;
  gap: 0.75rem;
}

.ranking-name {
  overflow: hidden;
  color: var(--p-text-color);
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ranking-value {
  flex-shrink: 0;
  color: var(--neo-accent);
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

.ranking-track {
  height: 0.5rem;
  overflow: hidden;
  border-radius: 9999px;
  background: var(--neo-panel-soft);
}

.ranking-bar {
  display: block;
  height: 100%;
  border-radius: 9999px;
  background: linear-gradient(90deg, #006935, #8cc63f);
  transition: width 0.6s ease;
}

.ranking-subtitle {
  color: var(--p-text-muted-color);
  font-size: 0.78rem;
}
</style>
