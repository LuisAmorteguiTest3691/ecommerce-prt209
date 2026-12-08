<script setup lang="ts">
import Button from 'primevue/button'
import DatePicker from 'primevue/datepicker'
import Dialog from 'primevue/dialog'
import FloatLabel from 'primevue/floatlabel'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import { useToast } from 'primevue/usetoast'
import { computed, reactive, ref, watch } from 'vue'

import type { ApiError } from '@/modules/common/http/types'

import { discountPeriodApi } from '../api/discountPeriodApi'
import type { DiscountPeriod, DiscountPeriodRequest } from '../types/discount-period.types'

const props = defineProps<{
  period: DiscountPeriod | null
}>()

const emit = defineEmits<{
  saved: []
}>()

const visible = defineModel<boolean>('visible', { required: true })

const toast = useToast()

const form = reactive({
  name: '',
  startAt: null as Date | null,
  endAt: null as Date | null,
})
const errors = reactive({ name: '', startAt: '', endAt: '' })
const saving = ref(false)

const isEditing = computed(() => props.period !== null)
const title = computed(() => (isEditing.value ? 'Editar periodo' : 'Nuevo periodo'))

watch(visible, (opened) => {
  if (!opened) {
    return
  }
  form.name = props.period?.name ?? ''
  form.startAt = props.period ? new Date(props.period.startAt) : null
  form.endAt = props.period ? new Date(props.period.endAt) : null
  errors.name = ''
  errors.startAt = ''
  errors.endAt = ''
})

function validate(): boolean {
  errors.name = form.name.trim() ? '' : 'El nombre es obligatorio.'
  errors.startAt = form.startAt ? '' : 'La fecha inicial es obligatoria.'
  errors.endAt = form.endAt ? '' : 'La fecha final es obligatoria.'
  if (form.startAt && form.endAt && form.endAt <= form.startAt) {
    errors.endAt = 'La fecha final debe ser posterior a la inicial.'
  }
  return !errors.name && !errors.startAt && !errors.endAt
}

async function save() {
  if (!validate()) {
    return
  }
  const request: DiscountPeriodRequest = {
    name: form.name.trim(),
    startAt: (form.startAt as Date).toISOString(),
    endAt: (form.endAt as Date).toISOString(),
  }
  saving.value = true
  try {
    const result = props.period
      ? await discountPeriodApi.update(props.period.id, request)
      : await discountPeriodApi.create(request)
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
    :style="{ width: '32rem' }"
    :breakpoints="{ '575px': '92vw' }"
  >
    <form class="period-form" @submit.prevent="save">
      <div class="field">
        <FloatLabel variant="on">
          <InputText
            id="period-name"
            v-model="form.name"
            maxlength="100"
            :invalid="!!errors.name"
            fluid
          />
          <label for="period-name">Nombre</label>
        </FloatLabel>
        <Message v-if="errors.name" severity="error" size="small" variant="simple">
          {{ errors.name }}
        </Message>
      </div>

      <div class="field-row">
        <div class="field">
          <FloatLabel variant="on">
            <DatePicker
              input-id="period-start"
              v-model="form.startAt"
              show-time
              hour-format="24"
              date-format="dd/mm/yy"
              show-icon
              icon-display="input"
              :invalid="!!errors.startAt"
              fluid
            />
            <label for="period-start">Inicio</label>
          </FloatLabel>
          <Message v-if="errors.startAt" severity="error" size="small" variant="simple">
            {{ errors.startAt }}
          </Message>
        </div>

        <div class="field">
          <FloatLabel variant="on">
            <DatePicker
              input-id="period-end"
              v-model="form.endAt"
              show-time
              hour-format="24"
              date-format="dd/mm/yy"
              show-icon
              icon-display="input"
              :min-date="form.startAt ?? undefined"
              :invalid="!!errors.endAt"
              fluid
            />
            <label for="period-end">Fin</label>
          </FloatLabel>
          <Message v-if="errors.endAt" severity="error" size="small" variant="simple">
            {{ errors.endAt }}
          </Message>
        </div>
      </div>

      <div class="actions">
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

<style scoped>
.period-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  padding-top: 0.75rem;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.field-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(12rem, 1fr));
  gap: 1.5rem;
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
}
</style>
