<script setup lang="ts">
import Button from 'primevue/button'
import Tag from 'primevue/tag'
import { useToast } from 'primevue/usetoast'
import { computed, onMounted, ref } from 'vue'

import { categoryApi } from '@/modules/catalog/api/categoryApi'
import type { Category } from '@/modules/catalog/types/category.types'
import DataTableView from '@/modules/common/components/DataTableView.vue'
import type { ApiError } from '@/modules/common/http/types'
import type { TableColumn } from '@/modules/common/types/table.types'
import { formatCurrency } from '@/modules/common/utils/format'

import { reportApi } from '../api/reportApi'
import RankingCard from '../components/RankingCard.vue'
import type {
  ActiveProduct,
  FrequentCustomer,
  RankingEntry,
  TopSellingProduct,
} from '../types/report.types'

const RANKING_SIZE = 5
const NO_STOCK = 0

interface ActiveProductRow extends ActiveProduct {
  categoryName: string
}

const toast = useToast()

const topSelling = ref<TopSellingProduct[]>([])
const frequentCustomers = ref<FrequentCustomer[]>([])
const activeProducts = ref<ActiveProduct[]>([])
const categories = ref<Category[]>([])
const loading = ref(false)

const categoryNames = computed(
  () => new Map(categories.value.map((category) => [category.id, category.name])),
)

const unitsSold = computed(() =>
  topSelling.value.reduce((sum, product) => sum + product.totalQuantity, 0),
)
const salesAmount = computed(() =>
  topSelling.value.reduce((sum, product) => sum + product.totalAmount, 0),
)
const outOfStock = computed(
  () => activeProducts.value.filter((product) => product.stock <= NO_STOCK).length,
)

const topSellingEntries = computed<RankingEntry[]>(() =>
  topSelling.value.slice(0, RANKING_SIZE).map((product) => ({
    key: product.productId,
    title: product.name,
    subtitle: `SKU ${product.sku} · ${formatCurrency(product.totalAmount)}`,
    value: product.totalQuantity,
    valueLabel: `${product.totalQuantity} und.`,
  })),
)

const frequentCustomerEntries = computed<RankingEntry[]>(() =>
  frequentCustomers.value.slice(0, RANKING_SIZE).map((customer) => ({
    key: customer.customerId,
    title: customer.fullName,
    subtitle: `Documento ${customer.documentNumber} · ${customer.totalOrders} pedidos`,
    value: customer.totalSpent,
    valueLabel: formatCurrency(customer.totalSpent),
  })),
)

const activeProductRows = computed<ActiveProductRow[]>(() =>
  activeProducts.value.map((product) => ({
    ...product,
    categoryName: categoryNames.value.get(product.categoryId) ?? '—',
  })),
)

const columns: TableColumn[] = [
  { field: 'sku', header: 'SKU', sortable: true, filterable: true, width: '9rem' },
  { field: 'name', header: 'Producto', sortable: true, filterable: true },
  { field: 'categoryName', header: 'Categoría', sortable: true, filterable: true, width: '12rem' },
  { field: 'price', header: 'Precio', type: 'currency', sortable: true, width: '10rem' },
  { field: 'stock', header: 'Stock', sortable: true, width: '8rem' },
]

async function loadReports() {
  loading.value = true
  try {
    const [top, frequent, active, categoryList] = await Promise.all([
      reportApi.getTopSellingProducts(),
      reportApi.getFrequentCustomers(),
      reportApi.getActiveProducts(),
      categoryApi.getAll(),
    ])
    topSelling.value = top.response
    frequentCustomers.value = frequent.response
    activeProducts.value = active.response
    categories.value = categoryList.response
  } catch (error) {
    toast.add({
      severity: 'error',
      summary: 'Reportes',
      detail: (error as ApiError).message,
      life: 5000,
    })
  } finally {
    loading.value = false
  }
}

onMounted(loadReports)
</script>

<template>
  <section class="reports">
    <div class="stats">
      <div class="stat is-accent">
        <span class="stat-icon"><i class="pi pi-dollar" /></span>
        <span class="stat-label">Ventas del top 5</span>
        <span class="stat-value">{{ formatCurrency(salesAmount) }}</span>
      </div>
      <div class="stat">
        <span class="stat-icon"><i class="pi pi-shopping-bag" /></span>
        <span class="stat-label">Unidades del top 5</span>
        <span class="stat-value">{{ unitsSold }}</span>
      </div>
      <div class="stat">
        <span class="stat-icon"><i class="pi pi-users" /></span>
        <span class="stat-label">Clientes en el ranking</span>
        <span class="stat-value">{{ frequentCustomers.length }}</span>
      </div>
      <div class="stat">
        <span class="stat-icon"><i class="pi pi-box" /></span>
        <span class="stat-label">Productos activos</span>
        <span class="stat-value">
          {{ activeProducts.length }}
          <Tag
            v-if="outOfStock"
            :value="`${outOfStock} sin stock`"
            severity="danger"
            class="ml-1 align-middle"
          />
        </span>
      </div>
    </div>

    <div class="rankings">
      <RankingCard
        title="Productos más vendidos"
        icon="pi pi-chart-bar"
        :entries="topSellingEntries"
        :loading="loading"
        empty-message="Aún no hay ventas pagadas."
      />
      <RankingCard
        title="Clientes frecuentes"
        icon="pi pi-star"
        :entries="frequentCustomerEntries"
        :loading="loading"
        empty-message="Aún no hay clientes frecuentes."
      />
    </div>

    <div class="rounded-2xl bg-white p-6 shadow-sm">
      <DataTableView
        :columns="columns"
        :rows="activeProductRows"
        :loading="loading"
        empty-message="No hay productos activos."
        search-placeholder="Buscar SKU, producto o categoría"
      >
        <template #toolbar>
          <h2 class="font-semibold text-surface-800">Productos activos e inventario</h2>
          <Button
            icon="pi pi-refresh"
            severity="secondary"
            text
            rounded
            size="small"
            aria-label="Actualizar"
            v-tooltip.top="'Actualizar reportes'"
            :loading="loading"
            @click="loadReports"
          />
        </template>
      </DataTableView>
    </div>
  </section>
</template>

<style scoped>
.reports {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(13rem, 1fr));
  gap: 1rem;
}

.stat {
  display: grid;
  grid-template-columns: auto 1fr;
  grid-template-rows: auto auto;
  column-gap: 0.85rem;
  align-items: center;
  padding: 1.1rem 1.25rem;
  border-radius: 1rem;
  background: #fff;
  box-shadow: 0 1px 3px rgb(0 0 0 / 0.08);
}

.stat.is-accent {
  background: linear-gradient(120deg, #00321a, #006935);
  color: #fff;
}

.stat-icon {
  display: grid;
  width: 2.5rem;
  height: 2.5rem;
  grid-row: span 2;
  place-items: center;
  border-radius: 0.75rem;
  background: rgb(140 198 63 / 0.18);
  color: var(--p-primary-700);
}

.is-accent .stat-icon {
  background: rgb(255 255 255 / 0.12);
  color: #8cc63f;
}

.stat-label {
  color: var(--p-surface-500);
  font-size: 0.75rem;
  font-weight: 600;
  letter-spacing: 0.05em;
  text-transform: uppercase;
}

.is-accent .stat-label {
  color: rgb(255 255 255 / 0.75);
}

.stat-value {
  font-size: 1.35rem;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

.rankings {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(22rem, 1fr));
  gap: 1rem;
}
</style>
