<script setup lang="ts">
import Button from 'primevue/button'
import Dialog from 'primevue/dialog'
import FloatLabel from 'primevue/floatlabel'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Textarea from 'primevue/textarea'
import { useToast } from 'primevue/usetoast'
import { computed, reactive, ref, watch } from 'vue'

import type { ApiError } from '@/modules/common/http/types'

import { categoryApi } from '../api/categoryApi'
import type { Category, CategoryRequest } from '../types/category.types'

const props = defineProps<{
  category: Category | null
}>()

const emit = defineEmits<{
  saved: []
}>()

const visible = defineModel<boolean>('visible', { required: true })

const toast = useToast()

const form = reactive({ code: '', name: '', description: '' })
const errors = reactive({ code: '', name: '' })
const saving = ref(false)

const isEditing = computed(() => props.category !== null)
const title = computed(() => (isEditing.value ? 'Editar categoría' : 'Nueva categoría'))

watch(visible, (opened) => {
  if (!opened) {
    return
  }
  form.code = props.category?.code ?? ''
  form.name = props.category?.name ?? ''
  form.description = props.category?.description ?? ''
  errors.code = ''
  errors.name = ''
})

function validate(): boolean {
  errors.code = form.code.trim() ? '' : 'El código es obligatorio.'
  errors.name = form.name.trim() ? '' : 'El nombre es obligatorio.'
  return !errors.code && !errors.name
}

async function save() {
  if (!validate()) {
    return
  }
  const request: CategoryRequest = {
    code: form.code.trim(),
    name: form.name.trim(),
    description: form.description.trim() || null,
  }
  saving.value = true
  try {
    const result = props.category
      ? await categoryApi.update(props.category.id, request)
      : await categoryApi.create(request)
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
    class="w-full max-w-lg"
  >
    <form class="flex flex-col gap-6 pt-3" @submit.prevent="save">
      <div class="flex flex-col gap-1">
        <FloatLabel variant="on">
          <InputText
            id="category-code"
            v-model="form.code"
            maxlength="20"
            :invalid="!!errors.code"
            fluid
          />
          <label for="category-code">Código</label>
        </FloatLabel>
        <Message v-if="errors.code" severity="error" size="small" variant="simple">
          {{ errors.code }}
        </Message>
      </div>

      <div class="flex flex-col gap-1">
        <FloatLabel variant="on">
          <InputText
            id="category-name"
            v-model="form.name"
            maxlength="100"
            :invalid="!!errors.name"
            fluid
          />
          <label for="category-name">Nombre</label>
        </FloatLabel>
        <Message v-if="errors.name" severity="error" size="small" variant="simple">
          {{ errors.name }}
        </Message>
      </div>

      <div class="flex flex-col gap-1">
        <FloatLabel variant="on">
          <Textarea
            id="category-description"
            v-model="form.description"
            maxlength="300"
            rows="3"
            auto-resize
            fluid
          />
          <label for="category-description">Descripción (opcional)</label>
        </FloatLabel>
        <small class="self-end text-muted-color">{{ form.description.length }}/300</small>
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
        <Button type="submit" label="Guardar" icon="pi pi-check" :loading="saving" />
      </div>
    </form>
  </Dialog>
</template>
