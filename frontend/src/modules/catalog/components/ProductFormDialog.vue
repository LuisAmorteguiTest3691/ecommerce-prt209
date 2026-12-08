<script setup lang="ts">
import Button from 'primevue/button'
import Dialog from 'primevue/dialog'
import FloatLabel from 'primevue/floatlabel'
import InputNumber from 'primevue/inputnumber'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Select from 'primevue/select'
import Textarea from 'primevue/textarea'
import { useToast } from 'primevue/usetoast'
import { computed, reactive, ref, watch } from 'vue'

import type { ApiError } from '@/modules/common/http/types'

import { productApi } from '../api/productApi'
import type { Category } from '../types/category.types'
import type { Product, ProductRequest } from '../types/product.types'

const props = defineProps<{
  product: Product | null
  categories: Category[]
}>()

const emit = defineEmits<{
  saved: []
}>()

const visible = defineModel<boolean>('visible', { required: true })

const toast = useToast()

const form = reactive({
  sku: '',
  categoryId: null as number | null,
  name: '',
  description: '',
  price: null as number | null,
})
const errors = reactive({ sku: '', categoryId: '', name: '', price: '' })
const saving = ref(false)

const isEditing = computed(() => props.product !== null)
const title = computed(() => (isEditing.value ? 'Editar producto' : 'Nuevo producto'))

const categoryOptions = computed(() =>
  props.categories.filter(
    (category) => category.active || category.id === props.product?.categoryId,
  ),
)

watch(visible, (opened) => {
  if (!opened) {
    return
  }
  form.sku = props.product?.sku ?? ''
  form.categoryId = props.product?.categoryId ?? null
  form.name = props.product?.name ?? ''
  form.description = props.product?.description ?? ''
  form.price = props.product?.price ?? null
  errors.sku = ''
  errors.categoryId = ''
  errors.name = ''
  errors.price = ''
})

function validate(): boolean {
  errors.sku = form.sku.trim() ? '' : 'El SKU es obligatorio.'
  errors.categoryId = form.categoryId ? '' : 'La categoría es obligatoria.'
  errors.name = form.name.trim() ? '' : 'El nombre es obligatorio.'
  errors.price = form.price === null ? 'El precio es obligatorio.' : ''
  return !errors.sku && !errors.categoryId && !errors.name && !errors.price
}

async function save() {
  if (!validate()) {
    return
  }
  const request: ProductRequest = {
    sku: form.sku.trim(),
    categoryId: form.categoryId as number,
    name: form.name.trim(),
    description: form.description.trim() || null,
    price: form.price as number,
  }
  saving.value = true
  try {
    const result = props.product
      ? await productApi.update(props.product.id, request)
      : await productApi.create(request)
    toast.add({ severity: 'success', summary: title.value, detail: result.message, life: 3000 })
    visible.value = false
    emit('saved')
  } catch (error) {
    toast.add({
      severity: 'error',
      summary: title.value,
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
    :header="title"
    modal
    :draggable="false"
    class="w-full max-w-xl"
  >
    <form class="flex flex-col gap-6 pt-3" @submit.prevent="save">
      <div class="grid gap-6 sm:grid-cols-2">
        <div class="flex flex-col gap-1">
          <FloatLabel variant="on">
            <InputText
              id="product-sku"
              v-model="form.sku"
              maxlength="30"
              :invalid="!!errors.sku"
              fluid
            />
            <label for="product-sku">SKU</label>
          </FloatLabel>
          <Message v-if="errors.sku" severity="error" size="small" variant="simple">
            {{ errors.sku }}
          </Message>
        </div>

        <div class="flex flex-col gap-1">
          <FloatLabel variant="on">
            <Select
              input-id="product-category"
              v-model="form.categoryId"
              :options="categoryOptions"
              option-label="name"
              option-value="id"
              filter
              auto-filter-focus
              :invalid="!!errors.categoryId"
              fluid
            />
            <label for="product-category">Categoría</label>
          </FloatLabel>
          <Message v-if="errors.categoryId" severity="error" size="small" variant="simple">
            {{ errors.categoryId }}
          </Message>
        </div>
      </div>

      <div class="flex flex-col gap-1">
        <FloatLabel variant="on">
          <InputText
            id="product-name"
            v-model="form.name"
            maxlength="150"
            :invalid="!!errors.name"
            fluid
          />
          <label for="product-name">Nombre</label>
        </FloatLabel>
        <Message v-if="errors.name" severity="error" size="small" variant="simple">
          {{ errors.name }}
        </Message>
      </div>

      <div class="flex flex-col gap-1">
        <FloatLabel variant="on">
          <InputNumber
            input-id="product-price"
            v-model="form.price"
            mode="currency"
            currency="COP"
            locale="es-CO"
            :min="0"
            :max-fraction-digits="2"
            :invalid="!!errors.price"
            fluid
          />
          <label for="product-price">Precio</label>
        </FloatLabel>
        <Message v-if="errors.price" severity="error" size="small" variant="simple">
          {{ errors.price }}
        </Message>
      </div>

      <div class="flex flex-col gap-1">
        <FloatLabel variant="on">
          <Textarea
            id="product-description"
            v-model="form.description"
            maxlength="500"
            rows="3"
            auto-resize
            fluid
          />
          <label for="product-description">Descripción (opcional)</label>
        </FloatLabel>
        <small class="self-end text-surface-400">{{ form.description.length }}/500</small>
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
