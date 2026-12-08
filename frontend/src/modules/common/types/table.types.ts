export type TableColumnType = 'text' | 'boolean'

export interface TableColumn {
  field: string
  header: string
  type?: TableColumnType
  sortable?: boolean
  filterable?: boolean
  width?: string
  trueLabel?: string
  falseLabel?: string
}
