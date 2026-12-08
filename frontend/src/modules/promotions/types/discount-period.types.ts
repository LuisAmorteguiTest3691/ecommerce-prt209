export interface DiscountPeriod {
  id: number
  name: string
  startAt: string
  endAt: string
  active: boolean
}

export interface DiscountPeriodRequest {
  name: string
  startAt: string
  endAt: string
}

export type DiscountPeriodStatus = 'current' | 'scheduled' | 'finished' | 'inactive'

export function periodStatus(period: DiscountPeriod, now = new Date()): DiscountPeriodStatus {
  if (!period.active) {
    return 'inactive'
  }
  if (now < new Date(period.startAt)) {
    return 'scheduled'
  }
  return now < new Date(period.endAt) ? 'current' : 'finished'
}
