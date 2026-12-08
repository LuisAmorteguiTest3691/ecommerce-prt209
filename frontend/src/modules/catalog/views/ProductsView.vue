<script setup lang="ts">
import { useToast } from 'primevue/usetoast'
import { computed, onMounted, ref } from 'vue'

import DataTableView from '@/modules/common/components/DataTableView.vue'
import type { ApiError } from '@/modules/common/http/types'
import type { TableColumn, TableLazyEvent } from '@/modules/common/types/table.types'

import { categoryApi } from '../api/categoryApi'
import { productApi } from '../api/productApi'
import type { Category } from '../types/category.types'
import type { Product, ProductSearchParams } from '../types/product.types'

const toast = useToast()

const products = ref<Product[]>([])
const categories = ref<Category[]>([])
const totalRecords = ref(0)
const loading = ref(false)

const columns = computed<TableColumn[]>(() => [
  { field: 'sku', header: 'SKU', filterable: true, width: '10rem' },
  { field: 'name', header: 'Nombre', filterable: true },
  {
    field: 'categoryId',
    header: 'Categoría',
    type: 'select',
    filterable: true,
    width: '13rem',
    options: categories.value.map((category) => ({ label: category.name, value: category.id })),
  },
  { field: 'price', header: 'Precio', type: 'currency', width: '10rem' },
  {
    field: 'active',
    header: 'Estado',
    type: 'boolean',
    filterable: true,
    width: '9rem',
    trueLabel: 'Activo',
    falseLabel: 'Inactivo',
  },
])

function toSearchParams(event: TableLazyEvent): ProductSearchParams {
  const { filters } = event
  return {
    name: (filters.name ?? filters.global) as string | undefined,
    sku: filters.sku as string | undefined,
    categoryId: filters.categoryId as number | undefined,
    active: filters.active as boolean | undefined,
    page: event.page,
    size: event.rows,
  }
}

async function loadProducts(event: TableLazyEvent) {
  loading.value = true
  try {
    const result = await productApi.search(toSearchParams(event))
    products.value = result.response.content
    totalRecords.value = result.response.totalElements
  } catch (error) {
    showError(error)
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  try {
    const result = await categoryApi.getAll()
    categories.value = result.response
  } catch (error) {
    showError(error)
  }
}

function showError(error: unknown) {
  toast.add({
    severity: 'error',
    summary: 'Productos',
    detail: (error as ApiError).message,
    life: 5000,
  })
}

onMounted(async () => {
  await loadCategories()
  await loadProducts({ page: 0, rows: 10, filters: {} })
})
</script>

<template>
  <section class="rounded-2xl bg-white p-6 shadow-sm">
    <DataTableView
      :columns="columns"
      :rows="products"
      :loading="loading"
      lazy
      :total-records="totalRecords"
      empty-message="No hay productos registrados."
      search-placeholder="Buscar por nombre"
      @lazy-load="loadProducts"
    >
      <template #toolbar>
        <p class="text-sm text-surface-500">Productos del catálogo con su precio y categoría</p>
      </template>
    </DataTableView>
  </section>
</template>
