<script setup lang="ts">
import Button from 'primevue/button'
import Drawer from 'primevue/drawer'
import InputNumber from 'primevue/inputnumber'
import Message from 'primevue/message'
import ToggleSwitch from 'primevue/toggleswitch'
import { useToast } from 'primevue/usetoast'
import { ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'

import type { ApiError } from '@/modules/common/http/types'
import { formatCurrency } from '@/modules/common/utils/format'
import { orderApi } from '@/modules/orders/api/orderApi'
import type { OrderRequest } from '@/modules/orders/types/order.types'

import { MAX_QUANTITY_PER_PRODUCT, useCartStore } from '../store/cart.store'

const props = defineProps<{
  hasProfile: boolean
  hasActivePeriod: boolean
}>()

const visible = defineModel<boolean>('visible', { required: true })

const cart = useCartStore()
const toast = useToast()
const router = useRouter()

const randomOrder = ref(false)
const submitting = ref(false)

function changeQuantity(productId: number, value: number | null) {
  cart.setQuantity(productId, value ?? 1)
}

async function checkout() {
  if (!props.hasProfile || cart.isEmpty) {
    return
  }
  const request: OrderRequest = {
    items: cart.items.map((item) => ({ productId: item.product.id, quantity: item.quantity })),
    randomOrder: randomOrder.value,
  }
  submitting.value = true
  try {
    const result = await orderApi.createMine(request)
    cart.clear()
    randomOrder.value = false
    visible.value = false
    toast.add({
      severity: 'success',
      summary: `Pedido ${result.response.orderNumber}`,
      detail: `Creado por ${formatCurrency(result.response.total)}. Ya puedes pagarlo en Mis pedidos.`,
      life: 5000,
    })
    await router.push({ name: 'my-orders' })
  } catch (error) {
    toast.add({
      severity: 'error',
      summary: 'No se pudo crear el pedido',
      detail: (error as ApiError).message,
      life: 6000,
    })
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <Drawer
    v-model:visible="visible"
    position="right"
    header="Tu carrito"
    class="w-full! md:w-[30rem]!"
  >
    <div class="cart">
      <div v-if="cart.isEmpty" class="cart-empty">
        <i class="pi pi-shopping-cart" />
        <p class="font-semibold text-surface-700">Tu carrito está vacío</p>
        <p class="text-sm text-surface-500">Agrega productos desde el catálogo.</p>
      </div>

      <ul v-else class="cart-list">
        <li v-for="item in cart.items" :key="item.product.id" class="cart-item">
          <div class="cart-item-head">
            <div class="min-w-0">
              <p class="cart-item-name">{{ item.product.name }}</p>
              <p class="cart-item-price">{{ formatCurrency(item.product.price) }} c/u</p>
            </div>
            <Button
              icon="pi pi-trash"
              severity="danger"
              text
              rounded
              size="small"
              aria-label="Quitar del carrito"
              v-tooltip.left="'Quitar'"
              @click="cart.remove(item.product.id)"
            />
          </div>
          <div class="cart-item-foot">
            <InputNumber
              :model-value="item.quantity"
              show-buttons
              button-layout="horizontal"
              :min="1"
              :max="MAX_QUANTITY_PER_PRODUCT"
              size="small"
              increment-button-icon="pi pi-plus"
              decrement-button-icon="pi pi-minus"
              input-class="w-14 text-center"
              @update:model-value="changeQuantity(item.product.id, $event)"
            />
            <span class="cart-item-total">
              {{ formatCurrency(item.product.price * item.quantity) }}
            </span>
          </div>
        </li>
      </ul>
    </div>

    <template #footer>
      <div v-if="!cart.isEmpty" class="checkout">
        <label class="random-option" for="cart-random-order">
          <ToggleSwitch v-model="randomOrder" input-id="cart-random-order" />
          <span>
            <span class="block font-semibold text-surface-800">Pedido aleatorio</span>
            <span class="block text-xs text-surface-500">
              {{
                hasActivePeriod
                  ? 'Con el periodo de descuento vigente recibe un descuento adicional.'
                  : 'Solo recibe descuento cuando hay un periodo de descuento vigente.'
              }}
            </span>
          </span>
        </label>

        <div class="summary">
          <span>Subtotal ({{ cart.count }} unidades)</span>
          <span class="summary-value">{{ formatCurrency(cart.subtotal) }}</span>
        </div>
        <p class="text-xs text-surface-500">
          Los descuentos se calculan al confirmar y los verás en el detalle del pedido.
        </p>

        <Message v-if="!hasProfile" severity="warn" size="small">
          Antes de comprar registra tus datos en
          <RouterLink :to="{ name: 'my-profile' }" class="font-semibold underline">
            Mi perfil
          </RouterLink>
          .
        </Message>

        <Button
          label="Confirmar pedido"
          icon="pi pi-check"
          class="btn-flash"
          fluid
          :loading="submitting"
          :disabled="!hasProfile"
          @click="checkout"
        />
      </div>
    </template>
  </Drawer>
</template>

<style scoped>
.cart {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.cart-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.35rem;
  padding: 3rem 1rem;
  text-align: center;
}

.cart-empty .pi {
  margin-bottom: 0.5rem;
  color: var(--p-primary-600);
  font-size: 2.5rem;
}

.cart-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.cart-item {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  padding: 0.85rem 1rem;
  border: 1px solid var(--p-surface-200);
  border-radius: 0.75rem;
}

.cart-item-head,
.cart-item-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
}

.cart-item-name {
  overflow: hidden;
  color: var(--p-surface-800);
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cart-item-price {
  color: var(--p-surface-500);
  font-size: 0.8rem;
}

.cart-item-total {
  color: var(--p-primary-800);
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

.checkout {
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
  padding-top: 1rem;
  border-top: 1px solid var(--p-surface-200);
}

.random-option {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem 1rem;
  border-radius: 0.75rem;
  background: var(--p-surface-50);
  cursor: pointer;
}

.summary {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  color: var(--p-surface-600);
}

.summary-value {
  color: var(--p-primary-800);
  font-size: 1.25rem;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}
</style>
