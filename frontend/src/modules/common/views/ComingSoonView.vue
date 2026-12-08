<script setup lang="ts">
import { useRoute } from 'vue-router'

const route = useRoute()
</script>

<template>
  <section
    class="flex flex-col items-center justify-center rounded-2xl bg-white p-12 text-center shadow-sm"
  >
    <i class="pi pi-wrench mb-4 text-4xl text-primary-600" />
    <h2 class="text-xl font-semibold text-surface-800">{{ route.meta.title }}</h2>
    <p class="mt-2 text-surface-500">Esta pantalla la construiremos en los próximos pasos.</p>
  </section>
</template>
