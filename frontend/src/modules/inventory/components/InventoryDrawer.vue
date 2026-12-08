<script setup lang="ts">
import Button from 'primevue/button'
import Dialog from 'primevue/dialog'
import FloatLabel from 'primevue/floatlabel'
import InputNumber from 'primevue/inputnumber'
import Message from 'primevue/message'
import Textarea from 'primevue/textarea'
import { useToast } from 'primevue/usetoast'
import { computed, reactive, ref, watch } from 'vue'
import Button from 'primevue/button'

import type { Product } from '@/modules/catalog/types/product.types'
import type { ApiError } from '@/modules/common/http/types'

import { inventoryApi } from '../api/inventoryApi'
import type { Inventory, InventoryOperation } from '../types/inventory.types'

const OPERATIONS: Record<
  InventoryOperation,
  { title: string; quantityLabel: string; icon: string; minimum: number; reasonRequired: boolean }
> = {
  entry: {
    title: 'Registrar entrada',
    quantityLabel: 'Cantidad que ingresa',
    icon: 'pi pi-plus-circle',
    minimum: 1,
    reasonRequired: false,
  },
  exit: {
    title: 'Registrar salida',
    quantityLabel: 'Cantidad que sale',
    icon: 'pi pi-minus-circle',
    minimum: 1,
    reasonRequired: false,
  },
  adjust: {
    title: 'Ajustar inventario',
    quantityLabel: 'Nueva cantidad en stock',
    icon: 'pi pi-sliders-h',
    minimum: 0,
    reasonRequired: true,
  },
  minStock: {
    title: 'Cambiar stock mínimo',
    quantityLabel: 'Stock mínimo',
    icon: 'pi pi-flag',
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
const showReason = computed(() => props.operation !== 'minStock')

const resultingQuantity = computed(() => {
  if (form.quantity === null || props.operation === 'minStock') {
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
    :header="config.title"
    modal
    :draggable="false"
    class="w-full max-w-md"
  >
    <form class="flex flex-col gap-6 pt-1" @submit.prevent="save">
      <div class="flex items-center gap-3 rounded-xl bg-surface-50 px-4 py-3">
        <i :class="config.icon" class="text-xl text-primary-700" />
        <div class="min-w-0">
          <p class="truncate font-semibold text-surface-700">{{ product?.name }}</p>
          <p class="text-sm text-surface-500">
            Stock actual: <strong>{{ currentQuantity }}</strong>
            <template v-if="resultingQuantity !== null">
              → quedará en <strong>{{ resultingQuantity }}</strong>
            </template>
          </p>
        </div>
      </div>

      <div class="flex flex-col gap-1">
        <FloatLabel variant="on">
          <InputNumber
            input-id="operation-quantity"
            v-model="form.quantity"
            :min="0"
            :use-grouping="false"
            :invalid="!!errors.quantity"
            show-buttons
            fluid
          />
          <label for="operation-quantity">{{ config.quantityLabel }}</label>
        </FloatLabel>
        <Message v-if="errors.quantity" severity="error" size="small" variant="simple">
          {{ errors.quantity }}
        </Message>
      </div>

      <div v-if="showReason" class="flex flex-col gap-1">
        <FloatLabel variant="on">
          <Textarea
            id="operation-reason"
            v-model="form.reason"
            maxlength="250"
            rows="2"
            auto-resize
            :invalid="!!errors.reason"
            fluid
          />
          <label for="operation-reason">
            {{ config.reasonRequired ? 'Motivo' : 'Motivo (opcional)' }}
          </label>
        </FloatLabel>
        <div class="flex items-start justify-between gap-2">
          <Message v-if="errors.reason" severity="error" size="small" variant="simple">
            {{ errors.reason }}
          </Message>
          <small class="ml-auto text-surface-400">{{ form.reason.length }}/250</small>
        </div>
      </div>

      <div class="flex justify-end gap-2">
        <Button
          type="button"
          label="Cancelar"
          severity="secondary"
          text
          :disabled="saving"
          @click="visible = false"
        />
        <Button
          type="submit"
          label="Guardar"
          icon="pi pi-check"
          class="btn-flash"
          :loading="saving"
        />
      </div>
    </form>
  </Dialog>
</template>
