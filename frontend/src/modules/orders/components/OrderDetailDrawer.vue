<script setup lang="ts">
import Drawer from 'primevue/drawer'
import Tag from 'primevue/tag'
import { computed } from 'vue'

import { formatCurrency, formatDateTime } from '@/modules/common/utils/format'

import { ORDER_STATUS_META, type Order } from '../types/order.types'

const props = defineProps<{
  order: Order | null
}>()

const visible = defineModel<boolean>('visible', { required: true })

const status = computed(() => (props.order ? ORDER_STATUS_META[props.order.status] : null))
</script>

<template>
  <Drawer
    v-model:visible="visible"
    position="right"
    :header="order ? `Pedido ${order.orderNumber}` : 'Pedido'"
    class="w-full! md:w-[34rem]!"
  >
    <div v-if="order" class="detail">
      <div class="detail-meta">
        <span class="text-sm text-muted-color">{{ formatDateTime(order.orderDate) }}</span>
        <div class="flex flex-wrap gap-2">
          <Tag v-if="order.randomOrder" value="Aleatorio" severity="info" icon="pi pi-sparkles" />
          <Tag v-if="status" :value="status.label" :severity="status.severity" />
        </div>
      </div>

      <section>
        <h3 class="detail-title">Productos</h3>
        <ul class="item-list">
          <li v-for="item in order.items" :key="item.productId" class="item">
            <div class="min-w-0">
              <p class="item-name">{{ item.productName }}</p>
              <p class="item-sub">
                SKU {{ item.productSku }} · {{ item.quantity }} ×
                {{ formatCurrency(item.unitPrice) }}
              </p>
            </div>
            <span class="item-total">{{ formatCurrency(item.lineTotal) }}</span>
          </li>
        </ul>
      </section>

      <section>
        <h3 class="detail-title">Descuentos aplicados</h3>
        <ul v-if="order.discounts.length" class="item-list">
          <li v-for="discount in order.discounts" :key="discount.discountTypeId" class="item">
            <div class="min-w-0">
              <p class="item-name">{{ discount.name }}</p>
              <p class="item-sub">{{ discount.percentage }}%</p>
            </div>
            <span class="item-total text-positive">-{{ formatCurrency(discount.amount) }}</span>
          </li>
        </ul>
        <p v-else class="text-sm text-muted-color">Este pedido no tuvo descuentos.</p>
      </section>

      <section class="totals">
        <div class="total-row">
          <span>Subtotal</span>
          <span>{{ formatCurrency(order.subtotal) }}</span>
        </div>
        <div class="total-row">
          <span>Descuentos</span>
          <span class="text-positive">-{{ formatCurrency(order.discountTotal) }}</span>
        </div>
        <div class="total-row is-grand">
          <span>Total</span>
          <span>{{ formatCurrency(order.total) }}</span>
        </div>
      </section>

      <slot name="actions" :order="order" />
    </div>
  </Drawer>
</template>

<style scoped>
.detail {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.detail-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
}

.detail-title {
  margin-bottom: 0.6rem;
  color: var(--p-text-muted-color);
  font-size: 0.75rem;
  font-weight: 600;
  letter-spacing: 0.06em;
  text-transform: uppercase;
}

.item-list {
  display: flex;
  flex-direction: column;
  border: 1px solid var(--neo-border);
  border-radius: 0.75rem;
}

.item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  padding: 0.75rem 1rem;
}

.item + .item {
  border-top: 1px solid var(--neo-border);
}

.item-name {
  overflow: hidden;
  color: var(--p-text-color);
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-sub {
  color: var(--p-text-muted-color);
  font-size: 0.8rem;
}

.item-total {
  flex-shrink: 0;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}

.totals {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  padding: 1rem 1.25rem;
  border-radius: 0.75rem;
  background: var(--neo-panel-soft);
}

.total-row {
  display: flex;
  justify-content: space-between;
  color: var(--p-text-muted-color);
  font-variant-numeric: tabular-nums;
}

.total-row.is-grand {
  padding-top: 0.5rem;
  border-top: 1px dashed var(--neo-border);
  color: var(--neo-accent);
  font-size: 1.15rem;
  font-weight: 700;
}
</style>
