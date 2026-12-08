import { mount } from '@vue/test-utils'
import PrimeVue from 'primevue/config'
import { describe, expect, it } from 'vitest'

import type { RankingEntry } from '../../types/report.types'
import RankingCard from '../RankingCard.vue'

const entries: RankingEntry[] = [
  { key: 1, title: 'Balón de fútbol', subtitle: 'SKU DEP-001', value: 40, valueLabel: '40 und.' },
  { key: 2, title: 'Monitor LG', subtitle: 'SKU TEC-005', value: 10, valueLabel: '10 und.' },
]

function mountCard(props: Partial<InstanceType<typeof RankingCard>['$props']> = {}) {
  return mount(RankingCard, {
    props: {
      title: 'Productos más vendidos',
      icon: 'pi pi-chart-bar',
      entries,
      loading: false,
      emptyMessage: 'Aún no hay ventas pagadas.',
      ...props,
    },
    global: { plugins: [PrimeVue] },
  })
}

describe('RankingCard', () => {
  it('muestra el título y un elemento por cada registro en orden', () => {
    const wrapper = mountCard()

    expect(wrapper.text()).toContain('Productos más vendidos')
    const items = wrapper.findAll('.ranking-item')
    expect(items).toHaveLength(2)
    expect(items[0]!.text()).toContain('Balón de fútbol')
    expect(items[0]!.text()).toContain('40 und.')
  })

  it('resalta solo el primer puesto', () => {
    const positions = mountCard().findAll('.ranking-position')

    expect(positions[0]!.classes()).toContain('is-top')
    expect(positions[1]!.classes()).not.toContain('is-top')
  })

  it('dibuja las barras proporcionales al mayor valor', () => {
    const bars = mountCard().findAll('.ranking-bar')

    expect(bars[0]!.attributes('style')).toContain('width: 100%')
    expect(bars[1]!.attributes('style')).toContain('width: 25%')
  })

  it('muestra el mensaje vacío cuando no hay registros', () => {
    const wrapper = mountCard({ entries: [] })

    expect(wrapper.text()).toContain('Aún no hay ventas pagadas.')
    expect(wrapper.findAll('.ranking-item')).toHaveLength(0)
  })

  it('muestra marcadores de carga mientras consulta', () => {
    const wrapper = mountCard({ loading: true })

    expect(wrapper.findAll('.ranking-item')).toHaveLength(0)
    expect(wrapper.findAll('.p-skeleton')).toHaveLength(5)
  })
})
