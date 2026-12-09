import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

import { useAuthStore } from '@/modules/auth/store/auth.store'
import { productApi } from '@/modules/catalog/api/productApi'
import { inventoryApi } from '@/modules/inventory/api/inventoryApi'
import { orderApi } from '@/modules/orders/api/orderApi'
import { ORDER_STATUS_IDS, OrderStatus } from '@/modules/orders/types/order.types'
import { discountPeriodApi } from '@/modules/promotions/api/discountPeriodApi'

import {
  lowStockNotifications,
  pendingOrderNotifications,
  promotionNotifications,
  type AppNotification,
} from '../types/notification.types'

const PENDING_ORDERS_LIMIT = 20

export const useNotificationsStore = defineStore('notifications', () => {
  const authStore = useAuthStore()

  const items = ref<AppNotification[]>([])
  const loading = ref(false)
  const failed = ref(false)

  const count = computed(() => items.value.length)

  async function loadAdmin(): Promise<AppNotification[]> {
    const [orders, lowStock, period] = await Promise.all([
      orderApi.search({
        statusId: ORDER_STATUS_IDS[OrderStatus.Pending],
        page: 0,
        size: PENDING_ORDERS_LIMIT,
      }),
      inventoryApi.getLowStock(),
      discountPeriodApi.getCurrent(),
    ])
    const products = await Promise.all(
      lowStock.response.map((inventory) => productApi.getById(inventory.productId)),
    )
    const lowStockEntries = lowStock.response.map((inventory, index) => ({
      inventory,
      product: products[index]!.response,
    }))
    return [
      ...pendingOrderNotifications(orders.response.content, 'orders'),
      ...lowStockNotifications(lowStockEntries),
      ...promotionNotifications(period.response, 'promotions'),
    ]
  }

  async function loadCustomer(): Promise<AppNotification[]> {
    const [orders, period] = await Promise.all([orderApi.getMine(), discountPeriodApi.getCurrent()])
    return [
      ...pendingOrderNotifications(orders.response, 'my-orders'),
      ...promotionNotifications(period.response, 'shop'),
    ]
  }

  async function refresh() {
    loading.value = true
    failed.value = false
    try {
      items.value = authStore.isAdmin ? await loadAdmin() : await loadCustomer()
    } catch {
      failed.value = true
    } finally {
      loading.value = false
    }
  }

  return { items, loading, failed, count, refresh }
})
