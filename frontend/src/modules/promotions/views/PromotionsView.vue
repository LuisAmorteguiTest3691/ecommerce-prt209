<script setup lang="ts">
import Button from 'primevue/button'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import { computed, onMounted, ref } from 'vue'

import DataTableView from '@/modules/common/components/DataTableView.vue'
import type { ApiError } from '@/modules/common/http/types'
import type { TableColumn } from '@/modules/common/types/table.types'
import { formatDateTime } from '@/modules/common/utils/format'

import { discountPeriodApi } from '../api/discountPeriodApi'
import DiscountPeriodFormDialog from '../components/DiscountPeriodFormDialog.vue'
import {
  periodStatus,
  type DiscountPeriod,
  type DiscountPeriodStatus,
} from '../types/discount-period.types'

interface PeriodRow extends DiscountPeriod {
  status: DiscountPeriodStatus
}

const toast = useToast()
const confirm = useConfirm()

const periods = ref<DiscountPeriod[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const selectedPeriod = ref<DiscountPeriod | null>(null)

const columns: TableColumn[] = [
  { field: 'name', header: 'Nombre', sortable: true, filterable: true },
  { field: 'startAt', header: 'Inicio', type: 'datetime', sortable: true, width: '13rem' },
  { field: 'endAt', header: 'Fin', type: 'datetime', sortable: true, width: '13rem' },
  {
    field: 'status',
    header: 'Estado',
    type: 'select',
    filterable: true,
    width: '10rem',
    options: [
      { label: 'Vigente', value: 'current', severity: 'success' },
      { label: 'Programado', value: 'scheduled', severity: 'info' },
      { label: 'Finalizado', value: 'finished', severity: 'secondary' },
      { label: 'Inactivo', value: 'inactive', severity: 'danger' },
    ],
  },
]

const rows = computed<PeriodRow[]>(() =>
  periods.value.map((period) => ({ ...period, status: periodStatus(period) })),
)

const currentPeriod = computed(() => rows.value.find((row) => row.status === 'current'))

async function loadPeriods() {
  loading.value = true
  try {
    const result = await discountPeriodApi.getAll()
    periods.value = result.response
  } catch (error) {
    showError(error)
  } finally {
    loading.value = false
  }
}

function showError(error: unknown) {
  toast.add({
    severity: 'error',
    summary: 'Promociones',
    detail: (error as ApiError).message,
    life: 5000,
  })
}

function openCreate() {
  selectedPeriod.value = null
  dialogVisible.value = true
}

function openEdit(period: DiscountPeriod) {
  selectedPeriod.value = period
  dialogVisible.value = true
}

function confirmToggle(period: DiscountPeriod) {
  const deactivating = period.active
  confirm.require({
    header: deactivating ? 'Desactivar periodo' : 'Activar periodo',
    message: deactivating
      ? `¿Seguro que deseas desactivar "${period.name}"? Los pedidos dejarán de recibir sus descuentos.`
      : `¿Deseas activar nuevamente "${period.name}"?`,
    icon: deactivating ? 'pi pi-exclamation-triangle' : 'pi pi-check-circle',
    acceptProps: {
      label: deactivating ? 'Sí, desactivar' : 'Sí, activar',
      severity: deactivating ? 'danger' : 'success',
    },
    rejectProps: { label: 'Cancelar', severity: 'secondary', text: true },
    accept: () => toggleStatus(period),
  })
}

async function toggleStatus(period: DiscountPeriod) {
  try {
    const result = period.active
      ? await discountPeriodApi.deactivate(period.id)
      : await discountPeriodApi.activate(period.id)
    toast.add({ severity: 'success', summary: 'Promociones', detail: result.message, life: 3000 })
    await loadPeriods()
  } catch (error) {
    showError(error)
  }
}

onMounted(loadPeriods)
</script>

<template>
  <section class="flex flex-col gap-4">
    <div class="current-card" :class="{ 'is-empty': !currentPeriod }">
      <span class="current-icon">
        <i :class="currentPeriod ? 'pi pi-percentage' : 'pi pi-calendar-times'" />
      </span>
      <div class="min-w-0">
        <p class="current-label">Periodo de descuento vigente</p>
        <template v-if="currentPeriod">
          <p class="current-name">{{ currentPeriod.name }}</p>
          <p class="current-range">
            {{ formatDateTime(currentPeriod.startAt) }} — {{ formatDateTime(currentPeriod.endAt) }}
          </p>
        </template>
        <p v-else class="current-name">No hay un periodo de descuento vigente</p>
      </div>
    </div>

    <div class="rounded-2xl bg-white p-6 shadow-sm">
      <DataTableView
        :columns="columns"
        :rows="rows"
        :loading="loading"
        empty-message="No hay periodos de descuento registrados."
        search-placeholder="Buscar por nombre"
      >
        <template #toolbar>
          <Button
            label="Nuevo periodo"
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
    </div>

    <DiscountPeriodFormDialog
      v-model:visible="dialogVisible"
      :period="selectedPeriod"
      @saved="loadPeriods"
    />
  </section>
</template>

<style scoped>
.current-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.25rem 1.5rem;
  border-left: 4px solid #8cc63f;
  border-radius: 1rem;
  background: linear-gradient(110deg, #004f28, #006935 60%, #2e8a5a);
  box-shadow: 0 12px 30px -18px rgb(0 36 19 / 0.7);
  color: #ffffff;
}

.current-card.is-empty {
  border-left-color: var(--p-surface-300);
  background: #ffffff;
  color: var(--p-surface-700);
}

.current-icon {
  display: flex;
  width: 3rem;
  height: 3rem;
  flex: none;
  align-items: center;
  justify-content: center;
  border-radius: 9999px;
  background: rgb(255 255 255 / 0.15);
  font-size: 1.3rem;
}

.is-empty .current-icon {
  background: var(--p-surface-100);
  color: var(--p-surface-500);
}

.current-label {
  font-size: 0.72rem;
  font-weight: 600;
  letter-spacing: 0.04em;
  opacity: 0.8;
  text-transform: uppercase;
}

.current-name {
  font-size: 1.15rem;
  font-weight: 700;
}

.current-range {
  font-size: 0.85rem;
  opacity: 0.85;
}
</style>
