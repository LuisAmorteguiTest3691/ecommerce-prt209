export type TableColumnType = 'text' | 'boolean' | 'select' | 'currency'

export interface TableColumnOption {
  label: string
  value: string | number | boolean
}

export interface TableColumn {
  field: string
  header: string
  type?: TableColumnType
  sortable?: boolean
  filterable?: boolean
  width?: string
  trueLabel?: string
  falseLabel?: string
  options?: TableColumnOption[]
}

export type TableFilterValues = Record<string, string | number | boolean>

export interface TableLazyEvent {
  page: number
  rows: number
  filters: TableFilterValues
}
