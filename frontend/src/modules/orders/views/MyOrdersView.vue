<script setup lang="ts">
import Button from 'primevue/button'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'

import DataTableView from '@/modules/common/components/DataTableView.vue'
import type { ApiError } from '@/modules/common/http/types'
import type { TableColumn } from '@/modules/common/types/table.types'
import { formatCurrency } from '@/modules/common/utils/format'

import { orderApi } from '../api/orderApi'
import OrderDetailDrawer from '../components/OrderDetailDrawer.vue'
import { ORDER_STATUS_OPTIONS, OrderStatus, type Order } from '../types/order.types'

interface MyOrderRow extends Order {
  itemsCount: number
}

const toast = useToast()
const confirm = useConfirm()
const router = useRouter()

const orders = ref<Order[]>([])
const loading = ref(false)
const processingId = ref<number | null>(null)
const detailVisible = ref(false)
const selectedOrder = ref<Order | null>(null)

const rows = computed<MyOrderRow[]>(() =>
  [...orders.value]
    .sort((left, right) => right.orderDate.localeCompare(left.orderDate))
    .map((order) => ({
      ...order,
      itemsCount: order.items.reduce((sum, item) => sum + item.quantity, 0),
    })),
)

const pendingTotal = computed(() =>
  orders.value
    .filter((order) => order.status === OrderStatus.Pending)
    .reduce((sum, order) => sum + order.total, 0),
)

const columns: TableColumn[] = [
  { field: 'orderNumber', header: 'Pedido', filterable: true, width: '12rem' },
  { field: 'orderDate', header: 'Fecha', type: 'datetime', sortable: true, width: '13rem' },
  { field: 'itemsCount', header: 'Unidades', width: '7rem' },
  {
    field: 'randomOrder',
    header: 'Aleatorio',
    type: 'boolean',
    filterable: true,
    width: '8rem',
    trueLabel: 'Sí',
    falseLabel: 'No',
  },
  { field: 'discountTotal', header: 'Descuento', type: 'currency', width: '10rem' },
  { field: 'total', header: 'Total', type: 'currency', sortable: true, width: '10rem' },
  {
    field: 'status',
    header: 'Estado',
    type: 'select',
    filterable: true,
    width: '10rem',
    options: ORDER_STATUS_OPTIONS,
  },
]

function showError(error: unknown) {
  toast.add({
    severity: 'error',
    summary: 'Mis pedidos',
    detail: (error as ApiError).message,
    life: 5000,
  })
}

async function loadOrders() {
  loading.value = true
  try {
    const result = await orderApi.getMine()
    orders.value = result.response
    if (selectedOrder.value) {
      selectedOrder.value =
        result.response.find((order) => order.id === selectedOrder.value?.id) ?? null
    }
  } catch (error) {
    showError(error)
  } finally {
    loading.value = false
  }
}

function openDetail(order: Order) {
  selectedOrder.value = order
  detailVisible.value = true
}

function confirmPay(order: Order) {
  confirm.require({
    header: 'Pagar pedido',
    message: `¿Confirmas el pago de ${formatCurrency(order.total)} del pedido ${order.orderNumber}?`,
    icon: 'pi pi-credit-card',
    acceptProps: { label: 'Sí, pagar', severity: 'success' },
    rejectProps: { label: 'Volver', severity: 'secondary', text: true },
    accept: () => runAction(order, orderApi.payMine),
  })
}

function confirmCancel(order: Order) {
  confirm.require({
    header: 'Cancelar pedido',
    message: `¿Seguro que deseas cancelar el pedido ${order.orderNumber}?`,
    icon: 'pi pi-exclamation-triangle',
    acceptProps: { label: 'Sí, cancelar pedido', severity: 'danger' },
    rejectProps: { label: 'Volver', severity: 'secondary', text: true },
    accept: () => runAction(order, orderApi.cancelMine),
  })
}

async function runAction(order: Order, action: typeof orderApi.payMine) {
  processingId.value = order.id
  try {
    const result = await action(order.id)
    toast.add({ severity: 'success', summary: 'Mis pedidos', detail: result.message, life: 3000 })
    await loadOrders()
  } catch (error) {
    showError(error)
  } finally {
    processingId.value = null
  }
}

function isPending(order: Order): boolean {
  return order.status === OrderStatus.Pending
}

onMounted(loadOrders)
</script>

<template>
  <section class="flex flex-col gap-4">
    <div class="summary-grid">
      <div class="summary-card">
        <span class="summary-label">Pedidos</span>
        <span class="summary-value">{{ orders.length }}</span>
      </div>
      <div class="summary-card">
        <span class="summary-label">Pendientes de pago</span>
        <span class="summary-value">
          {{ orders.filter((order) => order.status === OrderStatus.Pending).length }}
        </span>
      </div>
      <div class="summary-card is-accent">
        <span class="summary-label">Valor por pagar</span>
        <span class="summary-value">{{ formatCurrency(pendingTotal) }}</span>
      </div>
    </div>

    <div class="rounded-2xl bg-white p-6 shadow-sm">
      <DataTableView
        :columns="columns"
        :rows="rows"
        :loading="loading"
        empty-message="Aún no tienes pedidos."
        search-placeholder="Buscar por número"
      >
        <template #toolbar>
          <Button
            label="Ir al catálogo"
            icon="pi pi-shop"
            size="small"
            class="btn-flash"
            @click="router.push({ name: 'shop' })"
          />
        </template>
        <template #actions="{ row }">
          <Button
            icon="pi pi-eye"
            text
            rounded
            size="small"
            aria-label="Ver detalle"
            v-tooltip.top="'Ver detalle'"
            @click="openDetail(row)"
          />
          <Button
            icon="pi pi-credit-card"
            severity="success"
            text
            rounded
            size="small"
            aria-label="Pagar"
            v-tooltip.top="'Pagar'"
            :disabled="!isPending(row)"
            :loading="processingId === row.id"
            @click="confirmPay(row)"
          />
          <Button
            icon="pi pi-times-circle"
            severity="danger"
            text
            rounded
            size="small"
            aria-label="Cancelar pedido"
            v-tooltip.top="'Cancelar'"
            :disabled="!isPending(row)"
            @click="confirmCancel(row)"
          />
        </template>
      </DataTableView>
    </div>

    <OrderDetailDrawer v-model:visible="detailVisible" :order="selectedOrder">
      <template #actions="{ order }">
        <div v-if="isPending(order)" class="flex gap-2">
          <Button
            label="Cancelar"
            icon="pi pi-times"
            severity="danger"
            outlined
            class="flex-1"
            @click="confirmCancel(order)"
          />
          <Button
            label="Pagar pedido"
            icon="pi pi-credit-card"
            class="btn-flash flex-1"
            :loading="processingId === order.id"
            @click="confirmPay(order)"
          />
        </div>
      </template>
    </OrderDetailDrawer>
  </section>
</template>

<style scoped>
.summary-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(12rem, 1fr));
  gap: 1rem;
}

.summary-card {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  padding: 1rem 1.25rem;
  border-radius: 1rem;
  background: #fff;
  box-shadow: 0 1px 3px rgb(0 0 0 / 0.08);
}

.summary-card.is-accent {
  background: linear-gradient(120deg, #00321a, #006935);
  color: #fff;
}

.summary-label {
  color: var(--p-surface-500);
  font-size: 0.75rem;
  font-weight: 600;
  letter-spacing: 0.05em;
  text-transform: uppercase;
}

.is-accent .summary-label {
  color: rgb(255 255 255 / 0.75);
}

.summary-value {
  font-size: 1.5rem;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}
</style>
