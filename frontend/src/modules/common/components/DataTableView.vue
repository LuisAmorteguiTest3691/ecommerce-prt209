<script setup lang="ts" generic="T extends object">
import { FilterMatchMode, FilterOperator } from '@primevue/core/api'
import Button from 'primevue/button'
import Column from 'primevue/column'
import DataTable, {
  type DataTableFilterMeta,
  type DataTableFilterMetaData,
  type DataTablePageEvent,
} from 'primevue/datatable'
import IconField from 'primevue/iconfield'
import InputIcon from 'primevue/inputicon'
import InputText from 'primevue/inputtext'
import Select from 'primevue/select'
import Tag from 'primevue/tag'
import { computed, onBeforeUnmount, ref, useSlots, watch } from 'vue'

import type {
  TableColumn,
  TableColumnOption,
  TableFilterValues,
  TableLazyEvent,
} from '../types/table.types'
import { formatCurrency, formatDateTime } from '../utils/format'

const SEARCH_DELAY_MS = 400

const props = withDefaults(
  defineProps<{
    columns: TableColumn[]
    rows: T[]
    dataKey?: string
    loading?: boolean
    emptyMessage?: string
    searchPlaceholder?: string
    lazy?: boolean
    totalRecords?: number
    searchable?: boolean
  }>(),
  {
    dataKey: 'id',
    loading: false,
    emptyMessage: 'No hay registros.',
    searchPlaceholder: 'Buscar...',
    lazy: false,
    totalRecords: 0,
    searchable: true,
  },
)

const emit = defineEmits<{
  lazyLoad: [event: TableLazyEvent]
}>()

const slots = useSlots()

const first = ref(0)
const pageSize = ref(10)
let searchTimer: ReturnType<typeof setTimeout> | undefined

const globalFilterFields = computed(() =>
  props.columns
    .filter((column) => column.filterable && isTextColumn(column))
    .map((column) => column.field),
)

function isTextColumn(column: TableColumn): boolean {
  return column.type === undefined || column.type === 'text'
}

function usesMatchModes(column: TableColumn): boolean {
  return !props.lazy && isTextColumn(column)
}

function createFilters(): DataTableFilterMeta {
  const filters: DataTableFilterMeta = {
    global: { value: null, matchMode: FilterMatchMode.CONTAINS },
  }
  for (const column of props.columns.filter((candidate) => candidate.filterable)) {
    filters[column.field] = usesMatchModes(column)
      ? {
          operator: FilterOperator.AND,
          constraints: [{ value: null, matchMode: FilterMatchMode.CONTAINS }],
        }
      : {
          value: null,
          matchMode: isTextColumn(column) ? FilterMatchMode.CONTAINS : FilterMatchMode.EQUALS,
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

function currentFilterValues(): TableFilterValues {
  const values: TableFilterValues = {}
  for (const [field, filter] of Object.entries(filters.value)) {
    if (typeof filter === 'string') {
      continue
    }
    const value = 'constraints' in filter ? filter.constraints[0]?.value : filter.value
    if (value !== null && value !== undefined && value !== '') {
      values[field] = value
    }
  }
  return values
}

function emitLazyLoad() {
  emit('lazyLoad', {
    page: Math.floor(first.value / pageSize.value),
    rows: pageSize.value,
    filters: currentFilterValues(),
  })
}

function reloadFromFirstPage() {
  first.value = 0
  if (props.lazy) {
    emitLazyLoad()
  }
}

function onPage(event: DataTablePageEvent) {
  first.value = event.first
  pageSize.value = event.rows
  if (props.lazy) {
    emitLazyLoad()
  }
}

function clearFilters() {
  filters.value = createFilters()
  reloadFromFirstPage()
}

watch(globalSearch, () => {
  if (!props.lazy) {
    return
  }
  clearTimeout(searchTimer)
  searchTimer = setTimeout(reloadFromFirstPage, SEARCH_DELAY_MS)
})

onBeforeUnmount(() => clearTimeout(searchTimer))

function booleanOptions(column: TableColumn): TableColumnOption[] {
  return [
    { label: column.trueLabel ?? 'Sí', value: true },
    { label: column.falseLabel ?? 'No', value: false },
  ]
}

function findOption(column: TableColumn, value: unknown): TableColumnOption | undefined {
  return column.options?.find((option) => option.value === value)
}

function cellValue(row: unknown, field: string): unknown {
  return (row as Record<string, unknown>)[field]
}

defineExpose({ reload: emitLazyLoad })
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
      <IconField v-if="searchable">
        <InputIcon class="pi pi-search" />
        <InputText v-model="globalSearch" :placeholder="searchPlaceholder" size="small" />
      </IconField>
    </div>
  </div>

  <DataTable
    v-model:filters="filters"
    v-model:first="first"
    :value="rows"
    :data-key="dataKey"
    :loading="loading"
    :lazy="lazy"
    :total-records="lazy ? totalRecords : undefined"
    :global-filter-fields="globalFilterFields"
    filter-display="menu"
    paginator
    :rows="pageSize"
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
    @page="onPage"
    @filter="reloadFromFirstPage"
  >
    <template #empty>{{ emptyMessage }}</template>
    <template #loading>Cargando...</template>

    <Column
      v-for="column in columns"
      :key="column.field"
      :column-key="column.field"
      :field="column.field"
      :header="column.header"
      :sortable="column.sortable && !lazy"
      :data-type="column.type === 'boolean' ? 'boolean' : 'text'"
      :show-filter-match-modes="usesMatchModes(column)"
      :show-filter-operator="usesMatchModes(column)"
      :show-add-button="usesMatchModes(column)"
      :style="column.width ? { width: column.width } : undefined"
    >
      <template v-if="column.type === 'boolean'" #body="{ data }">
        <Tag
          :value="
            cellValue(data, column.field) ? (column.trueLabel ?? 'Sí') : (column.falseLabel ?? 'No')
          "
          :severity="cellValue(data, column.field) ? 'success' : 'secondary'"
        />
      </template>
      <template v-else-if="column.type === 'select'" #body="{ data }">
        <Tag
          v-if="findOption(column, cellValue(data, column.field))?.severity"
          :value="findOption(column, cellValue(data, column.field))?.label"
          :severity="findOption(column, cellValue(data, column.field))?.severity"
        />
        <template v-else>{{ findOption(column, cellValue(data, column.field))?.label }}</template>
      </template>
      <template v-else-if="column.type === 'currency'" #body="{ data }">
        <span class="block text-right tabular-nums">
          {{ formatCurrency(cellValue(data, column.field) as number) }}
        </span>
      </template>
      <template v-else-if="column.type === 'datetime'" #body="{ data }">
        <span class="whitespace-nowrap">
          {{ formatDateTime(cellValue(data, column.field) as string) }}
        </span>
      </template>

      <template v-if="column.filterable" #filter="{ filterModel }">
        <Select
          v-if="column.type === 'boolean' || column.type === 'select'"
          v-model="filterModel.value"
          :options="column.type === 'boolean' ? booleanOptions(column) : column.options"
          option-label="label"
          option-value="value"
          placeholder="Todos"
          :filter="column.type === 'select'"
          auto-filter-focus
        />
        <InputText v-else v-model="filterModel.value" placeholder="Escribe para filtrar" />
      </template>
    </Column>

    <Column
      v-if="slots.actions"
      column-key="actions"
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
