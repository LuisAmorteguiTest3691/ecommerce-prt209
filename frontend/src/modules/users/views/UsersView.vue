<script setup lang="ts">
import Button from 'primevue/button'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import { computed, onMounted, ref } from 'vue'

import { useAuthStore } from '@/modules/auth/store/auth.store'
import DataTableView from '@/modules/common/components/DataTableView.vue'
import type { ApiError } from '@/modules/common/http/types'
import type { TableColumn } from '@/modules/common/types/table.types'

import { userApi } from '../api/userApi'
import UserFormDialog from '../components/UserFormDialog.vue'
import type { Role, User } from '../types/user.types'

interface UserRow extends User {
  rolesLabel: string
}

const authStore = useAuthStore()
const toast = useToast()
const confirm = useConfirm()

const users = ref<User[]>([])
const roles = ref<Role[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const selectedUser = ref<User | null>(null)

const roleNames = computed(() => new Map(roles.value.map((role) => [role.code, role.name])))

const rows = computed<UserRow[]>(() =>
  users.value.map((user) => ({
    ...user,
    rolesLabel: user.roles.map((code) => roleNames.value.get(code) ?? code).join(', '),
  })),
)

const columns: TableColumn[] = [
  { field: 'userName', header: 'Usuario', sortable: true, filterable: true },
  { field: 'email', header: 'Correo', sortable: true, filterable: true },
  { field: 'rolesLabel', header: 'Roles', filterable: true, width: '12rem' },
  {
    field: 'lastLoginAt',
    header: 'Último ingreso',
    type: 'datetime',
    sortable: true,
    width: '13rem',
  },
  {
    field: 'active',
    header: 'Estado',
    type: 'boolean',
    filterable: true,
    width: '8rem',
    trueLabel: 'Activo',
    falseLabel: 'Inactivo',
  },
]

function showError(error: unknown) {
  toast.add({
    severity: 'error',
    summary: 'Usuarios',
    detail: (error as ApiError).message,
    life: 5000,
  })
}

async function loadUsers() {
  loading.value = true
  try {
    const result = await userApi.getAll()
    users.value = result.response
  } catch (error) {
    showError(error)
  } finally {
    loading.value = false
  }
}

async function loadRoles() {
  try {
    const result = await userApi.getRoles()
    roles.value = result.response
  } catch (error) {
    showError(error)
  }
}

function openCreate() {
  selectedUser.value = null
  dialogVisible.value = true
}

function openEdit(user: User) {
  selectedUser.value = user
  dialogVisible.value = true
}

function isCurrentUser(user: User): boolean {
  return user.id === authStore.user?.userId
}

function confirmToggle(user: User) {
  const action = user.active ? 'desactivar' : 'activar'
  confirm.require({
    header: user.active ? 'Desactivar usuario' : 'Activar usuario',
    message: `¿Seguro que deseas ${action} a ${user.userName}?`,
    icon: 'pi pi-exclamation-triangle',
    acceptProps: {
      label: `Sí, ${action}`,
      severity: user.active ? 'danger' : 'success',
    },
    rejectProps: { label: 'Volver', severity: 'secondary', text: true },
    accept: () => toggleUser(user),
  })
}

async function toggleUser(user: User) {
  try {
    const result = user.active ? await userApi.deactivate(user.id) : await userApi.activate(user.id)
    toast.add({ severity: 'success', summary: 'Usuarios', detail: result.message, life: 3000 })
    await loadUsers()
  } catch (error) {
    showError(error)
  }
}

onMounted(() => Promise.all([loadUsers(), loadRoles()]))
</script>

<template>
  <section class="rounded-2xl neo-panel p-6 shadow-sm">
    <DataTableView
      :columns="columns"
      :rows="rows"
      :loading="loading"
      empty-message="No hay usuarios registrados."
      search-placeholder="Buscar usuario, correo o rol"
    >
      <template #toolbar>
        <Button
          label="Nuevo usuario"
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
          v-tooltip.top="
            isCurrentUser(row) ? 'Es tu usuario' : row.active ? 'Desactivar' : 'Activar'
          "
          :disabled="isCurrentUser(row)"
          @click="confirmToggle(row)"
        />
      </template>
    </DataTableView>

    <UserFormDialog
      v-model:visible="dialogVisible"
      :user="selectedUser"
      :roles="roles"
      @saved="loadUsers"
    />
  </section>
</template>
