export type TableColumnType = 'text' | 'boolean' | 'select' | 'currency' | 'datetime'

export interface TableColumnOption {
  label: string
  value: string | number | boolean
  severity?: string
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
