<script setup lang="ts">
import Button from 'primevue/button'
import FloatLabel from 'primevue/floatlabel'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Select from 'primevue/select'
import Skeleton from 'primevue/skeleton'
import Tag from 'primevue/tag'
import Textarea from 'primevue/textarea'
import { useToast } from 'primevue/usetoast'
import { computed, onMounted, reactive, ref } from 'vue'

import { useAuthStore } from '@/modules/auth/store/auth.store'
import type { ApiError } from '@/modules/common/http/types'
import { documentTypeApi } from '@/modules/master/api/documentTypeApi'
import type { DocumentType } from '@/modules/master/types/document-type.types'

import { customerApi } from '../api/customerApi'
import type { Customer, CustomerRequest } from '../types/customer.types'

const NOT_FOUND_STATUS = 404

const authStore = useAuthStore()
const toast = useToast()

const customer = ref<Customer | null>(null)
const documentTypes = ref<DocumentType[]>([])
const loading = ref(true)
const saving = ref(false)

const form = reactive({
  documentTypeId: null as number | null,
  documentNumber: '',
  firstName: '',
  lastName: '',
  phone: '',
  address: '',
})
const errors = reactive({ documentTypeId: '', documentNumber: '', firstName: '', lastName: '' })

const hasProfile = computed(() => customer.value !== null)
const initials = computed(() => {
  const source = customer.value?.fullName ?? authStore.user?.userName ?? ''
  return source
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((word) => word.charAt(0).toUpperCase())
    .join('')
})

function fillForm(data: Customer) {
  form.documentTypeId = data.documentTypeId
  form.documentNumber = data.documentNumber
  form.firstName = data.firstName
  form.lastName = data.lastName
  form.phone = data.phone ?? ''
  form.address = data.address ?? ''
}

async function loadCustomer() {
  try {
    const result = await customerApi.getMine()
    customer.value = result.response
    fillForm(result.response)
  } catch (error) {
    if ((error as ApiError).statusCode !== NOT_FOUND_STATUS) {
      throw error
    }
    customer.value = null
  }
}

async function loadData() {
  loading.value = true
  try {
    const [types] = await Promise.all([documentTypeApi.getAll(), loadCustomer()])
    documentTypes.value = types.response
  } catch (error) {
    toast.add({
      severity: 'error',
      summary: 'Mi perfil',
      detail: (error as ApiError).message,
      life: 5000,
    })
  } finally {
    loading.value = false
  }
}

function validate(): boolean {
  errors.documentTypeId = form.documentTypeId ? '' : 'El tipo de documento es obligatorio.'
  errors.documentNumber = form.documentNumber.trim() ? '' : 'El número de documento es obligatorio.'
  errors.firstName = form.firstName.trim() ? '' : 'Los nombres son obligatorios.'
  errors.lastName = form.lastName.trim() ? '' : 'Los apellidos son obligatorios.'
  return !errors.documentTypeId && !errors.documentNumber && !errors.firstName && !errors.lastName
}

function optionalText(value: string): string | null {
  const trimmed = value.trim()
  return trimmed ? trimmed : null
}

async function save() {
  if (!validate()) {
    return
  }
  const request: CustomerRequest = {
    documentTypeId: form.documentTypeId as number,
    documentNumber: form.documentNumber.trim(),
    firstName: form.firstName.trim(),
    lastName: form.lastName.trim(),
    phone: optionalText(form.phone),
    address: optionalText(form.address),
  }
  saving.value = true
  try {
    const result = hasProfile.value
      ? await customerApi.updateMine(request)
      : await customerApi.createMine(request)
    customer.value = result.response
    fillForm(result.response)
    toast.add({ severity: 'success', summary: 'Mi perfil', detail: result.message, life: 3000 })
  } catch (error) {
    toast.add({
      severity: 'error',
      summary: 'Mi perfil',
      detail: (error as ApiError).message,
      life: 5000,
    })
  } finally {
    saving.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <section class="profile-page">
    <div class="profile-header">
      <span class="profile-avatar">{{ initials }}</span>
      <div class="min-w-0 flex-1">
        <p class="profile-name">{{ customer?.fullName ?? authStore.user?.userName }}</p>
        <p class="profile-email">{{ authStore.user?.email }}</p>
      </div>
      <Tag
        v-if="!loading"
        :value="hasProfile ? 'Perfil completo' : 'Perfil pendiente'"
        :severity="hasProfile ? 'success' : 'warn'"
        :icon="hasProfile ? 'pi pi-check-circle' : 'pi pi-exclamation-circle'"
      />
    </div>

    <div class="profile-card">
      <div class="card-heading">
        <h2 class="card-title">Datos de cliente</h2>
        <p class="card-subtitle">Los usamos para registrar tus pedidos.</p>
      </div>

      <Message v-if="!loading && !hasProfile" severity="info" icon="pi pi-info-circle">
        Completa tus datos para poder realizar pedidos en la tienda.
      </Message>

      <div v-if="loading" class="profile-grid">
        <Skeleton v-for="index in 6" :key="index" height="2.75rem" />
      </div>

      <form v-else class="profile-form" @submit.prevent="save">
        <div class="profile-grid">
          <div class="field">
            <FloatLabel variant="on">
              <Select
                input-id="profile-document-type"
                v-model="form.documentTypeId"
                :options="documentTypes"
                option-label="name"
                option-value="id"
                :invalid="!!errors.documentTypeId"
                fluid
              />
              <label for="profile-document-type">Tipo de documento</label>
            </FloatLabel>
            <Message v-if="errors.documentTypeId" severity="error" size="small" variant="simple">
              {{ errors.documentTypeId }}
            </Message>
          </div>

          <div class="field">
            <FloatLabel variant="on">
              <InputText
                id="profile-document-number"
                v-model="form.documentNumber"
                maxlength="20"
                :invalid="!!errors.documentNumber"
                fluid
              />
              <label for="profile-document-number">Número de documento</label>
            </FloatLabel>
            <Message v-if="errors.documentNumber" severity="error" size="small" variant="simple">
              {{ errors.documentNumber }}
            </Message>
          </div>

          <div class="field">
            <FloatLabel variant="on">
              <InputText
                id="profile-first-name"
                v-model="form.firstName"
                maxlength="100"
                autocomplete="given-name"
                :invalid="!!errors.firstName"
                fluid
              />
              <label for="profile-first-name">Nombres</label>
            </FloatLabel>
            <Message v-if="errors.firstName" severity="error" size="small" variant="simple">
              {{ errors.firstName }}
            </Message>
          </div>

          <div class="field">
            <FloatLabel variant="on">
              <InputText
                id="profile-last-name"
                v-model="form.lastName"
                maxlength="100"
                autocomplete="family-name"
                :invalid="!!errors.lastName"
                fluid
              />
              <label for="profile-last-name">Apellidos</label>
            </FloatLabel>
            <Message v-if="errors.lastName" severity="error" size="small" variant="simple">
              {{ errors.lastName }}
            </Message>
          </div>

          <div class="field">
            <FloatLabel variant="on">
              <InputText
                id="profile-phone"
                v-model="form.phone"
                maxlength="20"
                autocomplete="tel"
                fluid
              />
              <label for="profile-phone">Teléfono (opcional)</label>
            </FloatLabel>
          </div>

          <div class="field field-wide">
            <FloatLabel variant="on">
              <Textarea
                id="profile-address"
                v-model="form.address"
                maxlength="250"
                rows="2"
                auto-resize
                fluid
              />
              <label for="profile-address">Dirección (opcional)</label>
            </FloatLabel>
          </div>
        </div>

        <div class="actions">
          <Button
            type="submit"
            :label="hasProfile ? 'Guardar cambios' : 'Registrar mis datos'"
            icon="pi pi-check"
            class="btn-flash"
            :loading="saving"
          />
        </div>
      </form>
    </div>
  </section>
</template>

<style scoped>
.profile-page {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.25rem 1.5rem;
  border-radius: 1rem;
  background: linear-gradient(120deg, #00321a, #006935);
  color: #fff;
  box-shadow: 0 12px 24px -12px rgb(0 50 26 / 0.6);
}

.profile-avatar {
  display: grid;
  width: 3.5rem;
  height: 3.5rem;
  flex-shrink: 0;
  place-items: center;
  border: 2px solid #8cc63f;
  border-radius: 9999px;
  background: rgb(255 255 255 / 0.1);
  font-size: 1.15rem;
  font-weight: 700;
}

.profile-name {
  overflow: hidden;
  font-size: 1.2rem;
  font-weight: 700;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.profile-email {
  color: rgb(255 255 255 / 0.75);
  font-size: 0.875rem;
}

.profile-card {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  padding: 1.75rem;
  border-radius: 1rem;
  background: #fff;
  box-shadow: 0 1px 3px rgb(0 0 0 / 0.08);
}

.card-title {
  color: var(--p-surface-800);
  font-size: 1.1rem;
  font-weight: 600;
}

.card-subtitle {
  margin-top: 0.15rem;
  color: var(--p-surface-500);
  font-size: 0.875rem;
}

.profile-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.profile-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(16rem, 1fr));
  gap: 1.5rem;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.field-wide {
  grid-column: 1 / -1;
}

.actions {
  display: flex;
  justify-content: flex-end;
}
</style>
