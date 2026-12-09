<script setup lang="ts">
import Button from 'primevue/button'
import Dialog from 'primevue/dialog'
import FloatLabel from 'primevue/floatlabel'
import InputNumber from 'primevue/inputnumber'
import Message from 'primevue/message'
import Textarea from 'primevue/textarea'
import { useToast } from 'primevue/usetoast'
import { computed, reactive, ref, watch } from 'vue'

import type { Product } from '@/modules/catalog/types/product.types'
import type { ApiError } from '@/modules/common/http/types'

import { inventoryApi } from '../api/inventoryApi'
import type { Inventory, InventoryOperation } from '../types/inventory.types'

const OPERATIONS: Record<
  InventoryOperation,
  {
    title: string
    quantityLabel: string
    icon: string
    tone: string
    minimum: number
    reasonRequired: boolean
  }
> = {
  entry: {
    title: 'Registrar entrada',
    quantityLabel: 'Cantidad que ingresa',
    icon: 'pi pi-plus-circle',
    tone: 'tone-entry',
    minimum: 1,
    reasonRequired: false,
  },
  exit: {
    title: 'Registrar salida',
    quantityLabel: 'Cantidad que sale',
    icon: 'pi pi-minus-circle',
    tone: 'tone-exit',
    minimum: 1,
    reasonRequired: false,
  },
  adjust: {
    title: 'Ajustar inventario',
    quantityLabel: 'Nueva cantidad en stock',
    icon: 'pi pi-sliders-h',
    tone: 'tone-adjust',
    minimum: 0,
    reasonRequired: true,
  },
  minStock: {
    title: 'Cambiar stock mínimo',
    quantityLabel: 'Stock mínimo',
    icon: 'pi pi-flag',
    tone: 'tone-min',
    minimum: 0,
    reasonRequired: false,
  },
}

const props = defineProps<{
  product: Product | null
  inventory: Inventory | null
  operation: InventoryOperation
}>()

const emit = defineEmits<{
  saved: []
}>()

const visible = defineModel<boolean>('visible', { required: true })

const toast = useToast()

const form = reactive({ quantity: null as number | null, reason: '' })
const errors = reactive({ quantity: '', reason: '' })
const saving = ref(false)

const config = computed(() => OPERATIONS[props.operation])
const currentQuantity = computed(() => props.inventory?.quantity ?? 0)
const previewLabel = computed(() => (props.operation === 'minStock' ? 'Mínimo' : 'Stock'))
const previewBase = computed(() =>
  props.operation === 'minStock' ? (props.inventory?.minStock ?? 0) : currentQuantity.value,
)
const showReason = computed(() => props.operation !== 'minStock')

const resultingQuantity = computed(() => {
  if (form.quantity === null) {
    return null
  }
  if (props.operation === 'entry') {
    return currentQuantity.value + form.quantity
  }
  if (props.operation === 'exit') {
    return currentQuantity.value - form.quantity
  }
  return form.quantity
})

watch(visible, (opened) => {
  if (!opened) {
    return
  }
  form.quantity = props.operation === 'minStock' ? (props.inventory?.minStock ?? 0) : null
  form.reason = ''
  errors.quantity = ''
  errors.reason = ''
})

function validate(): boolean {
  errors.quantity = ''
  errors.reason = ''
  if (form.quantity === null || form.quantity < config.value.minimum) {
    errors.quantity =
      config.value.minimum > 0
        ? 'La cantidad debe ser mayor a cero.'
        : 'La cantidad es obligatoria.'
  } else if (props.operation === 'exit' && form.quantity > currentQuantity.value) {
    errors.quantity = `Solo hay ${currentQuantity.value} unidades disponibles.`
  } else if (props.operation === 'adjust' && form.quantity === currentQuantity.value) {
    errors.quantity = `El stock ya es ${currentQuantity.value}.`
  }
  if (config.value.reasonRequired && !form.reason.trim()) {
    errors.reason = 'El motivo es obligatorio para un ajuste.'
  }
  return !errors.quantity && !errors.reason
}

function execute(productId: number, quantity: number) {
  const reason = form.reason.trim() || null
  switch (props.operation) {
    case 'entry':
      return inventoryApi.registerEntry({ productId, quantity, reason })
    case 'exit':
      return inventoryApi.registerExit({ productId, quantity, reason })
    case 'adjust':
      return inventoryApi.adjust({ productId, newQuantity: quantity, reason: reason ?? '' })
    case 'minStock':
      return inventoryApi.updateMinStock(productId, { minStock: quantity })
  }
}

async function save() {
  if (!props.product || !validate()) {
    return
  }
  saving.value = true
  try {
    const result = await execute(props.product.id, form.quantity as number)
    toast.add({
      severity: 'success',
      summary: config.value.title,
      detail: result.message,
      life: 3000,
    })
    visible.value = false
    emit('saved')
  } catch (error) {
    toast.add({
      severity: 'error',
      summary: config.value.title,
      detail: (error as ApiError).message,
      life: 5000,
    })
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <Dialog
    v-model:visible="visible"
    modal
    :draggable="false"
    :style="{ width: '27rem' }"
    :breakpoints="{ '575px': '92vw' }"
    :pt="{
      header: { style: 'padding: 1.25rem 1.5rem; border-bottom: 1px solid var(--neo-border)' },
      content: { style: 'padding: 1.5rem' },
      footer: { style: 'padding: 1rem 1.5rem; border-top: 1px solid var(--neo-border)' },
    }"
  >
    <template #header>
      <div class="dialog-heading">
        <span class="operation-badge" :class="config.tone">
          <i :class="config.icon" />
        </span>
        <div class="dialog-heading-text">
          <p class="dialog-title">{{ config.title }}</p>
          <p class="dialog-subtitle">{{ product?.name }}</p>
        </div>
      </div>
    </template>

    <form id="inventory-operation-form" class="operation-form" @submit.prevent="save">
      <div class="preview" :class="config.tone">
        <div class="preview-item">
          <span class="preview-label">{{ previewLabel }} actual</span>
          <span class="preview-value">{{ previewBase }}</span>
        </div>
        <i class="pi pi-arrow-right preview-arrow" />
        <div class="preview-item">
          <span class="preview-label">Quedará en</span>
          <span class="preview-value is-result">{{ resultingQuantity ?? '—' }}</span>
        </div>
      </div>

      <div class="field">
        <FloatLabel variant="on">
          <InputNumber
            input-id="operation-quantity"
            v-model="form.quantity"
            :min="0"
            :use-grouping="false"
            :invalid="!!errors.quantity"
            show-buttons
            button-layout="horizontal"
            increment-button-icon="pi pi-plus"
            decrement-button-icon="pi pi-minus"
            fluid
          />
          <label for="operation-quantity">{{ config.quantityLabel }}</label>
        </FloatLabel>
        <Message v-if="errors.quantity" severity="error" size="small" variant="simple">
          {{ errors.quantity }}
        </Message>
      </div>

      <div v-if="showReason" class="field">
        <FloatLabel variant="on">
          <Textarea
            id="operation-reason"
            v-model="form.reason"
            maxlength="250"
            rows="3"
            auto-resize
            :invalid="!!errors.reason"
            fluid
          />
          <label for="operation-reason">
            {{ config.reasonRequired ? 'Motivo' : 'Motivo (opcional)' }}
          </label>
        </FloatLabel>
        <div class="field-hint">
          <Message v-if="errors.reason" severity="error" size="small" variant="simple">
            {{ errors.reason }}
          </Message>
          <small class="field-counter">{{ form.reason.length }}/250</small>
        </div>
      </div>
    </form>

    <template #footer>
      <Button
        type="button"
        label="Cancelar"
        severity="secondary"
        outlined
        :disabled="saving"
        @click="visible = false"
      />
      <Button
        type="submit"
        form="inventory-operation-form"
        label="Guardar"
        icon="pi pi-check"
        class="btn-flash"
        :loading="saving"
      />
    </template>
  </Dialog>
</template>

<style scoped>
.tone-entry {
  --tone: light-dark(#15803d, #4ade80);
}

.tone-exit {
  --tone: light-dark(#dc2626, #f87171);
}

.tone-adjust {
  --tone: light-dark(#0284c7, #38bdf8);
}

.tone-min {
  --tone: light-dark(#006935, #a3e05a);
}

.dialog-heading {
  display: flex;
  min-width: 0;
  align-items: center;
  gap: 0.85rem;
}

.dialog-heading-text {
  min-width: 0;
}

.dialog-title {
  color: var(--p-text-color);
  font-size: 1.05rem;
  font-weight: 700;
  line-height: 1.3;
}

.dialog-subtitle {
  overflow: hidden;
  color: var(--p-text-muted-color);
  font-size: 0.8rem;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.operation-badge {
  display: flex;
  width: 2.6rem;
  height: 2.6rem;
  flex: none;
  align-items: center;
  justify-content: center;
  border-radius: 0.75rem;
  background: color-mix(in srgb, var(--tone) 16%, transparent);
  box-shadow: 0 0 18px -6px var(--tone);
  color: var(--tone);
  font-size: 1.15rem;
}

.operation-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.preview {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  padding: 1rem 1.25rem;
  border: 1px solid var(--neo-border);
  border-left: 3px solid var(--tone);
  border-radius: 0.75rem;
  background: var(--neo-panel-soft);
}

.preview-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.3rem;
}

.preview-label {
  color: var(--p-text-muted-color);
  font-size: 0.7rem;
  font-weight: 600;
  letter-spacing: 0.03em;
  text-transform: uppercase;
}

.preview-value {
  color: var(--p-text-color);
  font-size: 1.5rem;
  font-weight: 700;
  line-height: 1;
  font-variant-numeric: tabular-nums;
}

.preview-value.is-result {
  color: var(--tone);
}

.preview-arrow {
  color: var(--p-text-muted-color);
}

.field {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.field-hint {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 0.5rem;
}

.field-counter {
  margin-left: auto;
  color: var(--p-text-muted-color);
  font-size: 0.75rem;
}
</style>
