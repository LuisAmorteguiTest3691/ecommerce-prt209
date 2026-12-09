<script setup lang="ts">
import Button from 'primevue/button'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import { onMounted, ref } from 'vue'

import DataTableView from '@/modules/common/components/DataTableView.vue'
import type { ApiError } from '@/modules/common/http/types'
import type { TableColumn, TableLazyEvent } from '@/modules/common/types/table.types'

import { orderApi } from '../api/orderApi'
import OrderDetailDrawer from '../components/OrderDetailDrawer.vue'
import {
  ORDER_STATUS_IDS,
  ORDER_STATUS_OPTIONS,
  OrderStatus,
  type Order,
  type OrderSearchParams,
  type OrderStatusCode,
} from '../types/order.types'

const toast = useToast()
const confirm = useConfirm()

const orders = ref<Order[]>([])
const totalRecords = ref(0)
const loading = ref(false)
const lastLazyEvent = ref<TableLazyEvent>({ page: 0, rows: 10, filters: {} })
const detailVisible = ref(false)
const selectedOrder = ref<Order | null>(null)

const columns: TableColumn[] = [
  { field: 'orderNumber', header: 'Pedido', width: '12rem' },
  { field: 'orderDate', header: 'Fecha', type: 'datetime', width: '13rem' },
  { field: 'customerId', header: 'Cliente', width: '7rem' },
  {
    field: 'randomOrder',
    header: 'Aleatorio',
    type: 'boolean',
    width: '8rem',
    trueLabel: 'Sí',
    falseLabel: 'No',
  },
  { field: 'discountTotal', header: 'Descuento', type: 'currency', width: '10rem' },
  { field: 'total', header: 'Total', type: 'currency', width: '10rem' },
  {
    field: 'status',
    header: 'Estado',
    type: 'select',
    filterable: true,
    width: '10rem',
    options: ORDER_STATUS_OPTIONS,
  },
]

function toSearchParams(event: TableLazyEvent): OrderSearchParams {
  const status = event.filters.status as OrderStatusCode | undefined
  return {
    statusId: status ? ORDER_STATUS_IDS[status] : undefined,
    page: event.page,
    size: event.rows,
  }
}

async function loadOrders(event: TableLazyEvent) {
  lastLazyEvent.value = event
  loading.value = true
  try {
    const result = await orderApi.search(toSearchParams(event))
    orders.value = result.response.content
    totalRecords.value = result.response.totalElements
  } catch (error) {
    showError(error)
  } finally {
    loading.value = false
  }
}

function reloadOrders() {
  return loadOrders(lastLazyEvent.value)
}

function showError(error: unknown) {
  toast.add({
    severity: 'error',
    summary: 'Pedidos',
    detail: (error as ApiError).message,
    life: 5000,
  })
}

function openDetail(order: Order) {
  selectedOrder.value = order
  detailVisible.value = true
}

function confirmCancel(order: Order) {
  const paid = order.status === OrderStatus.Paid
  confirm.require({
    header: 'Cancelar pedido',
    message: paid
      ? `El pedido ${order.orderNumber} ya está pagado. Al cancelarlo, sus productos regresan al inventario. ¿Deseas continuar?`
      : `¿Seguro que deseas cancelar el pedido ${order.orderNumber}?`,
    icon: 'pi pi-exclamation-triangle',
    acceptProps: { label: 'Sí, cancelar pedido', severity: 'danger' },
    rejectProps: { label: 'Volver', severity: 'secondary', text: true },
    accept: () => cancelOrder(order),
  })
}

async function cancelOrder(order: Order) {
  try {
    const result = await orderApi.cancel(order.id)
    toast.add({ severity: 'success', summary: 'Pedidos', detail: result.message, life: 3000 })
    await reloadOrders()
  } catch (error) {
    showError(error)
  }
}

onMounted(reloadOrders)
</script>

<template>
  <section class="rounded-2xl neo-panel p-6 shadow-sm">
    <DataTableView
      :columns="columns"
      :rows="orders"
      :loading="loading"
      lazy
      :total-records="totalRecords"
      :searchable="false"
      empty-message="No hay pedidos registrados."
      @lazy-load="loadOrders"
    >
      <template #toolbar>
        <p class="text-sm text-muted-color">Pedidos de todos los clientes, del más reciente</p>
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
          icon="pi pi-times-circle"
          severity="danger"
          text
          rounded
          size="small"
          aria-label="Cancelar pedido"
          v-tooltip.top="'Cancelar pedido'"
          :disabled="row.status === OrderStatus.Cancelled"
          @click="confirmCancel(row)"
        />
      </template>
    </DataTableView>
    <OrderDetailDrawer v-model:visible="detailVisible" :order="selectedOrder" />
  </section>
</template>
