<script setup lang="ts">
import Button from 'primevue/button'
import { useToast } from 'primevue/usetoast'
import { computed, onMounted, ref } from 'vue'

import DataTableView from '@/modules/common/components/DataTableView.vue'
import type { ApiError } from '@/modules/common/http/types'
import type { TableColumn, TableLazyEvent } from '@/modules/common/types/table.types'

import { categoryApi } from '../api/categoryApi'
import { productApi } from '../api/productApi'
import ProductFormDialog from '../components/ProductFormDialog.vue'
import type { Category } from '../types/category.types'
import type { Product, ProductSearchParams } from '../types/product.types'

import { useConfirm } from 'primevue/useconfirm'

const toast = useToast()
const confirm = useConfirm()

const products = ref<Product[]>([])
const categories = ref<Category[]>([])
const totalRecords = ref(0)
const loading = ref(false)
const lastLazyEvent = ref<TableLazyEvent>({ page: 0, rows: 10, filters: {} })
const dialogVisible = ref(false)
const selectedProduct = ref<Product | null>(null)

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
  lastLazyEvent.value = event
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

function reloadProducts() {
  return loadProducts(lastLazyEvent.value)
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

function openCreate() {
  selectedProduct.value = null
  dialogVisible.value = true
}

function openEdit(product: Product) {
  selectedProduct.value = product
  dialogVisible.value = true
}

function confirmToggle(product: Product) {
  const deactivating = product.active
  confirm.require({
    header: deactivating ? 'Desactivar producto' : 'Activar producto',
    message: deactivating
      ? `¿Seguro que deseas desactivar el producto "${product.name}"? Dejará de mostrarse en la tienda.`
      : `¿Deseas activar nuevamente el producto "${product.name}"?`,
    icon: deactivating ? 'pi pi-exclamation-triangle' : 'pi pi-check-circle',
    acceptProps: {
      label: deactivating ? 'Sí, desactivar' : 'Sí, activar',
      severity: deactivating ? 'danger' : 'success',
    },
    rejectProps: { label: 'Cancelar', severity: 'secondary', text: true },
    accept: () => toggleStatus(product),
  })
}

async function toggleStatus(product: Product) {
  try {
    const result = product.active
      ? await productApi.deactivate(product.id)
      : await productApi.activate(product.id)
    toast.add({ severity: 'success', summary: 'Productos', detail: result.message, life: 3000 })
    await reloadProducts()
  } catch (error) {
    showError(error)
  }
}

onMounted(async () => {
  await loadCategories()
  await reloadProducts()
})
</script>

<template>
  <section class="rounded-2xl neo-panel p-6 shadow-sm">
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
        <Button
          label="Nuevo producto"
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
        <Button
          :icon="row.active ? 'pi pi-ban' : 'pi pi-check-circle'"
          :severity="row.active ? 'danger' : 'success'"
          text
          rounded
          size="small"
          :aria-label="row.active ? 'Desactivar' : 'Activar'"
          v-tooltip.top="row.active ? 'Desactivar' : 'Activar'"
          @click="confirmToggle(row)"
        />
      </template>
    </DataTableView>

    <ProductFormDialog
      v-model:visible="dialogVisible"
      :product="selectedProduct"
      :categories="categories"
      @saved="reloadProducts"
    />
  </section>
</template>
