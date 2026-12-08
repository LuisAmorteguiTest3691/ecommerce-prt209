<script setup lang="ts">
import Button from 'primevue/button'
import { useToast } from 'primevue/usetoast'
import { onMounted, ref } from 'vue'

import DataTableView from '@/modules/common/components/DataTableView.vue'
import type { ApiError } from '@/modules/common/http/types'
import type { TableColumn } from '@/modules/common/types/table.types'

import { categoryApi } from '../api/categoryApi'
import CategoryFormDialog from '../components/CategoryFormDialog.vue'
import type { Category } from '../types/category.types'

const toast = useToast()

const categories = ref<Category[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const selectedCategory = ref<Category | null>(null)

const columns: TableColumn[] = [
  { field: 'code', header: 'Código', sortable: true, filterable: true, width: '10rem' },
  { field: 'name', header: 'Nombre', sortable: true, filterable: true },
  { field: 'description', header: 'Descripción', filterable: true },
  {
    field: 'active',
    header: 'Estado',
    type: 'boolean',
    sortable: true,
    filterable: true,
    width: '9rem',
    trueLabel: 'Activa',
    falseLabel: 'Inactiva',
  },
]

async function loadCategories() {
  loading.value = true
  try {
    const result = await categoryApi.getAll()
    categories.value = result.response
  } catch (error) {
    toast.add({
      severity: 'error',
      summary: 'Categorías',
      detail: (error as ApiError).message,
      life: 5000,
    })
  } finally {
    loading.value = false
  }
}

function openCreate() {
  selectedCategory.value = null
  dialogVisible.value = true
}

function openEdit(category: Category) {
  selectedCategory.value = category
  dialogVisible.value = true
}

onMounted(loadCategories)
</script>

<template>
  <section class="rounded-2xl bg-white p-6 shadow-sm">
    <DataTableView
      :columns="columns"
      :rows="categories"
      :loading="loading"
      empty-message="No hay categorías registradas."
      search-placeholder="Buscar por código, nombre o descripción"
    >
      <template #toolbar>
        <Button
          label="Nueva categoría"
          icon="pi pi-plus"
          size="small"
          class="btn-flash"
          @click="openCreate"
        />
      </template>
      <template #actions="{ row }">
        <Button
          icon="pi pi-pencil"
          text
          rounded
          size="small"
          aria-label="Editar"
          v-tooltip.top="'Editar'"
          @click="openEdit(row)"
        />
      </template>
    </DataTableView>

    <CategoryFormDialog
      v-model:visible="dialogVisible"
      :category="selectedCategory"
      @saved="loadCategories"
    />
  </section>
</template>
