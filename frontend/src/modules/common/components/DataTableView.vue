<script setup lang="ts" generic="T extends object">
import { FilterMatchMode, FilterOperator } from '@primevue/core/api'
import Button from 'primevue/button'
import Column from 'primevue/column'
import DataTable, {
  type DataTableFilterMeta,
  type DataTableFilterMetaData,
} from 'primevue/datatable'
import IconField from 'primevue/iconfield'
import InputIcon from 'primevue/inputicon'
import InputText from 'primevue/inputtext'
import Select from 'primevue/select'
import Tag from 'primevue/tag'
import { computed, ref, useSlots } from 'vue'

import type { TableColumn } from '../types/table.types'

const props = withDefaults(
  defineProps<{
    columns: TableColumn[]
    rows: T[]
    dataKey?: string
    loading?: boolean
    emptyMessage?: string
    searchPlaceholder?: string
  }>(),
  {
    dataKey: 'id',
    loading: false,
    emptyMessage: 'No hay registros.',
    searchPlaceholder: 'Buscar...',
  },
)

const slots = useSlots()

const globalFilterFields = computed(() =>
  props.columns
    .filter((column) => column.filterable && column.type !== 'boolean')
    .map((column) => column.field),
)

function createFilters(): DataTableFilterMeta {
  const filters: DataTableFilterMeta = {
    global: { value: null, matchMode: FilterMatchMode.CONTAINS },
  }
  for (const column of props.columns.filter((candidate) => candidate.filterable)) {
    filters[column.field] =
      column.type === 'boolean'
        ? { value: null, matchMode: FilterMatchMode.EQUALS }
        : {
            operator: FilterOperator.AND,
            constraints: [{ value: null, matchMode: FilterMatchMode.CONTAINS }],
          }
  }
  return filters
}

const filters = ref<DataTableFilterMeta>(createFilters())

const globalSearch = computed({
  get: () => ((filters.value.global as DataTableFilterMetaData).value as string | null) ?? '',
  set: (value: string) => {
    ;(filters.value.global as DataTableFilterMetaData).value = value || null
  },
})

const hasActiveFilters = computed(() =>
  Object.values(filters.value).some((filter) => {
    if (typeof filter === 'string') {
      return false
    }
    const constraints = 'constraints' in filter ? filter.constraints : [filter]
    return constraints.some((constraint) => constraint.value !== null && constraint.value !== '')
  }),
)

function clearFilters() {
  filters.value = createFilters()
}

function booleanOptions(column: TableColumn) {
  return [
    { label: column.trueLabel ?? 'Sí', value: true },
    { label: column.falseLabel ?? 'No', value: false },
  ]
}
</script>

<template>
  <div class="mb-4 flex flex-wrap items-center justify-between gap-3">
    <div class="flex flex-wrap items-center gap-2">
      <slot name="toolbar" />
    </div>
    <div class="flex flex-wrap items-center gap-2">
      <Button
        label="Limpiar filtros"
        icon="pi pi-filter-slash"
        severity="secondary"
        outlined
        size="small"
        :disabled="!hasActiveFilters"
        @click="clearFilters"
      />
      <IconField>
        <InputIcon class="pi pi-search" />
        <InputText v-model="globalSearch" :placeholder="searchPlaceholder" size="small" />
      </IconField>
    </div>
  </div>

  <DataTable
    v-model:filters="filters"
    :value="rows"
    :data-key="dataKey"
    :loading="loading"
    :global-filter-fields="globalFilterFields"
    filter-display="menu"
    paginator
    :rows="10"
    :rows-per-page-options="[10, 25, 50]"
    paginator-template="FirstPageLink PrevPageLink PageLinks NextPageLink LastPageLink RowsPerPageDropdown CurrentPageReport"
    current-page-report-template="{first} - {last} de {totalRecords}"
    reorderable-columns
    resizable-columns
    column-resize-mode="fit"
    show-gridlines
    striped-rows
    removable-sort
    size="small"
  >
    <template #empty>{{ emptyMessage }}</template>
    <template #loading>Cargando...</template>

    <Column
      v-for="column in columns"
      :key="column.field"
      :field="column.field"
      :header="column.header"
      :sortable="column.sortable"
      :data-type="column.type === 'boolean' ? 'boolean' : 'text'"
      :show-filter-match-modes="column.type !== 'boolean'"
      :show-filter-operator="column.type !== 'boolean'"
      :show-add-button="column.type !== 'boolean'"
      :style="column.width ? { width: column.width } : undefined"
    >
      <template v-if="column.type === 'boolean'" #body="{ data }">
        <Tag
          :value="data[column.field] ? (column.trueLabel ?? 'Sí') : (column.falseLabel ?? 'No')"
          :severity="data[column.field] ? 'success' : 'secondary'"
        />
      </template>
      <template v-if="column.filterable" #filter="{ filterModel }">
        <Select
          v-if="column.type === 'boolean'"
          v-model="filterModel.value"
          :options="booleanOptions(column)"
          option-label="label"
          option-value="value"
          placeholder="Todos"
        />
        <InputText v-else v-model="filterModel.value" placeholder="Escribe para filtrar" />
      </template>
    </Column>

    <Column
      v-if="slots.actions"
      header="Acciones"
      :reorderable-column="false"
      class="w-32 text-center"
    >
      <template #body="{ data }">
        <slot name="actions" :row="data as T" />
      </template>
    </Column>
  </DataTable>
</template>
