<script setup lang="ts">
import Button from 'primevue/button'
import Dialog from 'primevue/dialog'
import FloatLabel from 'primevue/floatlabel'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import MultiSelect from 'primevue/multiselect'
import Password from 'primevue/password'
import { useToast } from 'primevue/usetoast'
import { computed, reactive, ref, watch } from 'vue'

import type { ApiError } from '@/modules/common/http/types'

import { userApi } from '../api/userApi'
import type { Role, User } from '../types/user.types'

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const SPECIAL_CHARACTER_PATTERN = /[^a-zA-Z0-9]/

const props = defineProps<{
  user: User | null
  roles: Role[]
}>()

const emit = defineEmits<{
  saved: []
}>()

const visible = defineModel<boolean>('visible', { required: true })

const toast = useToast()

const form = reactive({ userName: '', email: '', password: '', roles: [] as string[] })
const errors = reactive({ userName: '', email: '', password: '', roles: '' })
const saving = ref(false)

const isEditing = computed(() => props.user !== null)
const title = computed(() => (isEditing.value ? 'Editar usuario' : 'Nuevo usuario'))

watch(visible, (opened) => {
  if (!opened) {
    return
  }
  form.userName = props.user?.userName ?? ''
  form.email = props.user?.email ?? ''
  form.password = ''
  form.roles = props.user ? [...props.user.roles] : []
  errors.userName = ''
  errors.email = ''
  errors.password = ''
  errors.roles = ''
})

function passwordError(): string {
  if (isEditing.value) {
    return ''
  }
  if (form.password.length < 8) {
    return 'La contraseña debe tener al menos 8 caracteres.'
  }
  return SPECIAL_CHARACTER_PATTERN.test(form.password)
    ? ''
    : 'La contraseña debe contener al menos un carácter especial.'
}

function validate(): boolean {
  errors.userName = form.userName.trim() ? '' : 'El usuario es obligatorio.'
  errors.email = EMAIL_PATTERN.test(form.email.trim()) ? '' : 'Ingresa un correo válido.'
  errors.password = passwordError()
  errors.roles = form.roles.length ? '' : 'Asigna al menos un rol.'
  return !errors.userName && !errors.email && !errors.password && !errors.roles
}

async function save() {
  if (!validate()) {
    return
  }
  const base = { userName: form.userName.trim(), email: form.email.trim(), roles: form.roles }
  saving.value = true
  try {
    const result = props.user
      ? await userApi.update(props.user.id, base)
      : await userApi.create({ ...base, password: form.password })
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
    :style="{ width: '30rem' }"
    :breakpoints="{ '575px': '92vw' }"
  >
    <form class="user-form" @submit.prevent="save">
      <div class="field">
        <FloatLabel variant="on">
          <InputText
            id="user-name"
            v-model="form.userName"
            maxlength="50"
            :invalid="!!errors.userName"
            fluid
          />
          <label for="user-name">Usuario</label>
        </FloatLabel>
        <Message v-if="errors.userName" severity="error" size="small" variant="simple">
          {{ errors.userName }}
        </Message>
      </div>

      <div class="field">
        <FloatLabel variant="on">
          <InputText
            id="user-email"
            v-model="form.email"
            type="email"
            maxlength="150"
            :invalid="!!errors.email"
            fluid
          />
          <label for="user-email">Correo</label>
        </FloatLabel>
        <Message v-if="errors.email" severity="error" size="small" variant="simple">
          {{ errors.email }}
        </Message>
      </div>

      <div v-if="!isEditing" class="field">
        <FloatLabel variant="on">
          <Password
            input-id="user-password"
            v-model="form.password"
            :feedback="false"
            toggle-mask
            autocomplete="new-password"
            :invalid="!!errors.password"
            fluid
          />
          <label for="user-password">Contraseña</label>
        </FloatLabel>
        <Message v-if="errors.password" severity="error" size="small" variant="simple">
          {{ errors.password }}
        </Message>
        <small v-else class="field-hint">Mínimo 8 caracteres y un carácter especial.</small>
      </div>

      <div class="field">
        <FloatLabel variant="on">
          <MultiSelect
            input-id="user-roles"
            v-model="form.roles"
            :options="roles"
            option-label="name"
            option-value="code"
            display="chip"
            :invalid="!!errors.roles"
            fluid
          />
          <label for="user-roles">Roles</label>
        </FloatLabel>
        <Message v-if="errors.roles" severity="error" size="small" variant="simple">
          {{ errors.roles }}
        </Message>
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
.user-form {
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

.field-hint {
  color: var(--p-text-muted-color);
  font-size: 0.75rem;
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
}
</style>
