<script setup lang="ts">
import Column from 'primevue/column'
import DataTable from 'primevue/datatable'
import Drawer from 'primevue/drawer'
import Tag from 'primevue/tag'
import { useToast } from 'primevue/usetoast'
import { ref, watch } from 'vue'

import type { Product } from '@/modules/catalog/types/product.types'
import type { ApiError } from '@/modules/common/http/types'
import { formatDateTime } from '@/modules/common/utils/format'

import { inventoryApi } from '../api/inventoryApi'
import {
  MovementType,
  type Inventory,
  type InventoryMovement,
  type MovementTypeId,
} from '../types/inventory.types'

const props = defineProps<{
  product: Product | null
}>()

const visible = defineModel<boolean>('visible', { required: true })

const toast = useToast()

const inventory = ref<Inventory | null>(null)
const movements = ref<InventoryMovement[]>([])
const loading = ref(false)

const MOVEMENT_LABELS: Record<MovementTypeId, { label: string; severity: string; sign: string }> = {
  [MovementType.Entry]: { label: 'Entrada', severity: 'success', sign: '+' },
  [MovementType.Exit]: { label: 'Salida', severity: 'danger', sign: '−' },
  [MovementType.Adjustment]: { label: 'Ajuste', severity: 'info', sign: '±' },
}

async function loadInventory() {
  if (!props.product) {
    return
  }
  loading.value = true
  try {
    const [inventoryResult, movementsResult] = await Promise.all([
      inventoryApi.getByProduct(props.product.id),
      inventoryApi.getMovements(props.product.id),
    ])
    inventory.value = inventoryResult.response
    movements.value = movementsResult.response
  } catch (error) {
    toast.add({
      severity: 'error',
      summary: 'Inventario',
      detail: (error as ApiError).message,
      life: 5000,
    })
  } finally {
    loading.value = false
  }
}

watch(visible, (opened) => {
  if (opened) {
    inventory.value = null
    movements.value = []
    void loadInventory()
  }
})
</script>

<template>
  <Drawer
    v-model:visible="visible"
    position="right"
    :header="product?.name ?? 'Inventario'"
    class="w-full! md:w-[38rem]!"
  >
    <p class="mb-5 text-sm text-surface-500">SKU {{ product?.sku }}</p>

    <div class="mb-6 grid grid-cols-3 gap-3">
      <div class="stat-card">
        <span class="stat-label">Stock actual</span>
        <span class="stat-value">{{ inventory?.quantity ?? '—' }}</span>
      </div>
      <div class="stat-card">
        <span class="stat-label">Stock mínimo</span>
        <span class="stat-value">{{ inventory?.minStock ?? '—' }}</span>
      </div>
      <div class="stat-card">
        <span class="stat-label">Estado</span>
        <Tag
          v-if="inventory"
          :value="inventory.lowStock ? 'Stock bajo' : 'Normal'"
          :severity="inventory.lowStock ? 'warn' : 'success'"
          class="mt-1 self-start"
        />
      </div>
    </div>

    <h3 class="mb-3 text-base font-semibold text-surface-700">Movimientos</h3>
    <DataTable
      :value="movements"
      :loading="loading"
      data-key="id"
      size="small"
      striped-rows
      paginator
      :rows="8"
      scrollable
    >
      <template #empty>Este producto no tiene movimientos.</template>
      <Column header="Fecha" class="whitespace-nowrap">
        <template #body="{ data }">{{ formatDateTime(data.occurredAt) }}</template>
      </Column>
      <Column header="Tipo">
        <template #body="{ data }">
          <Tag
            :value="MOVEMENT_LABELS[data.movementTypeId as MovementTypeId].label"
            :severity="MOVEMENT_LABELS[data.movementTypeId as MovementTypeId].severity"
          />
        </template>
      </Column>
      <Column header="Cantidad" class="text-right tabular-nums">
        <template #body="{ data }">
          {{ MOVEMENT_LABELS[data.movementTypeId as MovementTypeId].sign }}{{ data.quantity }}
        </template>
      </Column>
      <Column header="Motivo">
        <template #body="{ data }">
          {{ data.reason ?? (data.orderId ? `Pedido #${data.orderId}` : '') }}
        </template>
      </Column>
      <Column field="createdBy" header="Usuario" />
    </DataTable>
  </Drawer>
</template>

<style scoped>
.stat-card {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  padding: 0.85rem 1rem;
  border: 1px solid var(--p-surface-200);
  border-left: 3px solid #8cc63f;
  border-radius: 0.75rem;
  background: var(--p-surface-50);
}

.stat-label {
  color: var(--p-surface-500);
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
}

.stat-value {
  color: var(--p-primary-800);
  font-size: 1.6rem;
  font-weight: 700;
  line-height: 1.1;
}
</style>
