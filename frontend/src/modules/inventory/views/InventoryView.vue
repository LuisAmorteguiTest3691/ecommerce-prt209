<script setup lang="ts">
import Button from 'primevue/button'
import Message from 'primevue/message'
import { useToast } from 'primevue/usetoast'
import { computed, onMounted, ref } from 'vue'

import { categoryApi } from '@/modules/catalog/api/categoryApi'
import { productApi } from '@/modules/catalog/api/productApi'
import type { Category } from '@/modules/catalog/types/category.types'
import type { Product, ProductSearchParams } from '@/modules/catalog/types/product.types'
import DataTableView from '@/modules/common/components/DataTableView.vue'
import type { ApiError } from '@/modules/common/http/types'
import type { TableColumn, TableLazyEvent } from '@/modules/common/types/table.types'

import { inventoryApi } from '../api/inventoryApi'
import InventoryDrawer from '../components/InventoryDrawer.vue'
import type { Inventory } from '../types/inventory.types'

interface LowStockItem {
  inventory: Inventory
  product: Product
}

const toast = useToast()

const products = ref<Product[]>([])
const categories = ref<Category[]>([])
const lowStockItems = ref<LowStockItem[]>([])
const totalRecords = ref(0)
const loading = ref(false)
const drawerVisible = ref(false)
const selectedProduct = ref<Product | null>(null)

const columns = computed<TableColumn[]>(() => [
  { field: 'sku', header: 'SKU', filterable: true, width: '10rem' },
  { field: 'name', header: 'Producto', filterable: true },
  {
    field: 'categoryId',
    header: 'Categoría',
    type: 'select',
    filterable: true,
    width: '13rem',
    options: categories.value.map((category) => ({ label: category.name, value: category.id })),
  },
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

async function loadLowStock() {
  try {
    const result = await inventoryApi.getLowStock()
    const productResults = await Promise.all(
      result.response.map((inventory) => productApi.getById(inventory.productId)),
    )
    lowStockItems.value = result.response.map((inventory, index) => ({
      inventory,
      product: productResults[index]!.response,
    }))
  } catch (error) {
    showError(error)
  }
}

function showError(error: unknown) {
  toast.add({
    severity: 'error',
    summary: 'Inventario',
    detail: (error as ApiError).message,
    life: 5000,
  })
}

function openInventory(product: Product) {
  selectedProduct.value = product
  drawerVisible.value = true
}

onMounted(async () => {
  await loadCategories()
  await Promise.all([loadProducts({ page: 0, rows: 10, filters: {} }), loadLowStock()])
})
</script>

<template>
  <section class="flex flex-col gap-4">
    <Message v-if="lowStockItems.length" severity="warn" icon="pi pi-exclamation-triangle">
      <p class="font-semibold">
        {{ lowStockItems.length }}
        {{ lowStockItems.length === 1 ? 'producto tiene' : 'productos tienen' }} stock bajo
      </p>
      <div class="mt-2 flex flex-wrap gap-2">
        <Button
          v-for="item in lowStockItems"
          :key="item.product.id"
          :label="`${item.product.name} · ${item.inventory.quantity}/${item.inventory.minStock}`"
          severity="warn"
          size="small"
          outlined
          @click="openInventory(item.product)"
        />
      </div>
    </Message>

    <div class="rounded-2xl neo-panel p-6 shadow-sm">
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
          <p class="text-sm text-muted-color">Selecciona un producto para ver su stock</p>
        </template>
        <template #actions="{ row }">
          <Button
            icon="pi pi-box"
            text
            rounded
            size="small"
            aria-label="Ver inventario"
            v-tooltip.top="'Ver inventario'"
            @click="openInventory(row)"
          />
        </template>
      </DataTableView>
    </div>

    <InventoryDrawer
      v-model:visible="drawerVisible"
      :product="selectedProduct"
      @changed="loadLowStock"
    />
  </section>
</template>
