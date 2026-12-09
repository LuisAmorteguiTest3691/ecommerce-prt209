<script setup lang="ts">
import Button from 'primevue/button'
import { useToast } from 'primevue/usetoast'
import { computed, onMounted, ref } from 'vue'

import DataTableView from '@/modules/common/components/DataTableView.vue'
import type { ApiError } from '@/modules/common/http/types'
import type { TableColumn, TableLazyEvent } from '@/modules/common/types/table.types'
import { userApi } from '@/modules/users/api/userApi'
import type { User } from '@/modules/users/types/user.types'

import { auditApi } from '../api/auditApi'
import AuditDetailDialog from '../components/AuditDetailDialog.vue'
import {
  AUDIT_ACTION_META,
  AUDIT_ENTITY_LABELS,
  type AuditLog,
  type AuditLogSearchParams,
} from '../types/audit.types'

const SYSTEM_USER_LABEL = 'Sistema'

const toast = useToast()

const logs = ref<AuditLog[]>([])
const users = ref<User[]>([])
const totalRecords = ref(0)
const loading = ref(false)
const lastLazyEvent = ref<TableLazyEvent>({ page: 0, rows: 10, filters: {} })
const detailVisible = ref(false)
const selectedLog = ref<AuditLog | null>(null)

const userNames = computed(() => new Map(users.value.map((user) => [user.id, user.userName])))

const columns = computed<TableColumn[]>(() => [
  { field: 'occurredAt', header: 'Fecha', type: 'datetime', width: '13rem' },
  {
    field: 'userId',
    header: 'Usuario',
    type: 'select',
    filterable: true,
    width: '12rem',
    options: users.value.map((user) => ({ label: user.userName, value: user.id })),
  },
  {
    field: 'action',
    header: 'Acción',
    type: 'select',
    width: '11rem',
    options: Object.entries(AUDIT_ACTION_META).map(([value, meta]) => ({
      value,
      label: meta.label,
      severity: meta.severity,
    })),
  },
  {
    field: 'entityName',
    header: 'Entidad',
    type: 'select',
    filterable: true,
    width: '10rem',
    options: Object.entries(AUDIT_ENTITY_LABELS).map(([value, label]) => ({ value, label })),
  },
  { field: 'entityId', header: 'Id', width: '6rem' },
])

const selectedUserName = computed(() => userLabel(selectedLog.value?.userId ?? null))

function userLabel(userId: number | null): string {
  return userId === null ? SYSTEM_USER_LABEL : (userNames.value.get(userId) ?? `#${userId}`)
}

function toSearchParams(event: TableLazyEvent): AuditLogSearchParams {
  return {
    entityName: event.filters.entityName as string | undefined,
    userId: event.filters.userId as number | undefined,
    page: event.page,
    size: event.rows,
  }
}

function showError(error: unknown) {
  toast.add({
    severity: 'error',
    summary: 'Auditoría',
    detail: (error as ApiError).message,
    life: 5000,
  })
}

async function loadLogs(event: TableLazyEvent) {
  lastLazyEvent.value = event
  loading.value = true
  try {
    const result = await auditApi.search(toSearchParams(event))
    logs.value = result.response.content
    totalRecords.value = result.response.totalElements
  } catch (error) {
    showError(error)
  } finally {
    loading.value = false
  }
}

async function loadUsers() {
  try {
    const result = await userApi.getAll()
    users.value = result.response
  } catch (error) {
    showError(error)
  }
}

function openDetail(log: AuditLog) {
  selectedLog.value = log
  detailVisible.value = true
}

onMounted(() => Promise.all([loadUsers(), loadLogs(lastLazyEvent.value)]))
</script>

<template>
  <section class="rounded-2xl neo-panel p-6 shadow-sm">
    <DataTableView
      :columns="columns"
      :rows="logs"
      :loading="loading"
      lazy
      :total-records="totalRecords"
      :searchable="false"
      empty-message="No hay registros de auditoría."
      @lazy-load="loadLogs"
    >
      <template #toolbar>
        <p class="text-sm text-muted-color">Eventos del sistema, del más reciente</p>
      </template>
      <template #actions="{ row }">
        <Button
          icon="pi pi-eye"
          text
          rounded
          size="small"
          aria-label="Ver detalle"
          v-tooltip.top="'Ver detalle'"
          @click="openDetail(row)"
        />
      </template>
    </DataTableView>

    <AuditDetailDialog
      v-model:visible="detailVisible"
      :log="selectedLog"
      :user-name="selectedUserName"
    />
  </section>
</template>
