<script setup lang="ts">
import Badge from 'primevue/badge'
import Button from 'primevue/button'
import IconField from 'primevue/iconfield'
import InputIcon from 'primevue/inputicon'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Paginator, { type PageState } from 'primevue/paginator'
import Select from 'primevue/select'
import Skeleton from 'primevue/skeleton'
import { useToast } from 'primevue/usetoast'
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { RouterLink } from 'vue-router'

import { categoryApi } from '@/modules/catalog/api/categoryApi'
import { productApi } from '@/modules/catalog/api/productApi'
import type { Category } from '@/modules/catalog/types/category.types'
import type { Product } from '@/modules/catalog/types/product.types'
import type { ApiError } from '@/modules/common/http/types'
import { formatCurrency, formatDateTime } from '@/modules/common/utils/format'
import { customerApi } from '@/modules/customers/api/customerApi'
import { discountPeriodApi } from '@/modules/promotions/api/discountPeriodApi'
import type { DiscountPeriod } from '@/modules/promotions/types/discount-period.types'

import CartDrawer from '../components/CartDrawer.vue'
import { MAX_PRODUCTS_PER_ORDER, useCartStore } from '../store/cart.store'

const PAGE_SIZE = 12
const SEARCH_DELAY_MS = 400
const NOT_FOUND_STATUS = 404

const cart = useCartStore()
const toast = useToast()

const products = ref<Product[]>([])
const categories = ref<Category[]>([])
const currentPeriod = ref<DiscountPeriod | null>(null)
const hasProfile = ref(true)
const totalRecords = ref(0)
const loading = ref(false)
const cartVisible = ref(false)

const search = ref('')
const categoryId = ref<number | null>(null)
const first = ref(0)
let searchTimer: ReturnType<typeof setTimeout> | undefined

const categoryNames = computed(
  () => new Map(categories.value.map((category) => [category.id, category.name])),
)

function showError(error: unknown) {
  toast.add({
    severity: 'error',
    summary: 'Catálogo',
    detail: (error as ApiError).message,
    life: 5000,
  })
}

async function loadProducts() {
  loading.value = true
  try {
    const result = await productApi.search({
      name: search.value.trim() || undefined,
      categoryId: categoryId.value ?? undefined,
      active: true,
      page: Math.floor(first.value / PAGE_SIZE),
      size: PAGE_SIZE,
    })
    products.value = result.response.content
    totalRecords.value = result.response.totalElements
  } catch (error) {
    showError(error)
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  const result = await categoryApi.getAll()
  categories.value = result.response.filter((category) => category.active)
}

async function loadCurrentPeriod() {
  const result = await discountPeriodApi.getCurrent()
  currentPeriod.value = result.response
}

async function loadProfileStatus() {
  try {
    await customerApi.getMine()
    hasProfile.value = true
  } catch (error) {
    if ((error as ApiError).statusCode !== NOT_FOUND_STATUS) {
      throw error
    }
    hasProfile.value = false
  }
}

function reloadFromFirstPage() {
  first.value = 0
  return loadProducts()
}

function onPage(event: PageState) {
  first.value = event.first
  return loadProducts()
}

function addToCart(product: Product) {
  if (!cart.add(product)) {
    toast.add({
      severity: 'warn',
      summary: 'Carrito',
      detail: `Un pedido puede tener máximo ${MAX_PRODUCTS_PER_ORDER} productos distintos.`,
      life: 4000,
    })
    return
  }
  toast.add({
    severity: 'success',
    summary: 'Carrito',
    detail: `${product.name} agregado.`,
    life: 1500,
  })
}

watch(search, () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(reloadFromFirstPage, SEARCH_DELAY_MS)
})

watch(categoryId, reloadFromFirstPage)

onBeforeUnmount(() => clearTimeout(searchTimer))

onMounted(async () => {
  try {
    await Promise.all([loadProducts(), loadCategories(), loadCurrentPeriod(), loadProfileStatus()])
  } catch (error) {
    showError(error)
  }
})
</script>

<template>
  <section class="shop">
    <div v-if="currentPeriod" class="promo-banner">
      <span class="promo-icon"><i class="pi pi-percentage" /></span>
      <div class="min-w-0">
        <p class="promo-title">{{ currentPeriod.name }}</p>
        <p class="promo-text">
          Hasta el {{ formatDateTime(currentPeriod.endAt) }} tus pedidos tienen descuento. Elige
          <strong>pedido aleatorio</strong> al confirmar y recibe un descuento adicional.
        </p>
      </div>
    </div>

    <Message v-if="!hasProfile" severity="warn" icon="pi pi-id-card">
      Para comprar primero debes registrar tus datos en
      <RouterLink :to="{ name: 'my-profile' }" class="font-semibold underline">Mi perfil</RouterLink
      >.
    </Message>

    <div class="toolbar">
      <IconField class="toolbar-search">
        <InputIcon class="pi pi-search" />
        <InputText v-model="search" placeholder="Buscar productos" fluid />
      </IconField>
      <Select
        v-model="categoryId"
        :options="categories"
        option-label="name"
        option-value="id"
        placeholder="Todas las categorías"
        show-clear
        class="toolbar-category"
      />
      <Button class="btn-flash" aria-label="Abrir carrito" @click="cartVisible = true">
        <template #default>
          <i class="pi pi-shopping-cart" />
          <span class="font-semibold">Carrito</span>
          <Badge v-if="cart.count" :value="cart.count" severity="contrast" />
        </template>
      </Button>
    </div>

    <div v-if="loading" class="product-grid">
      <Skeleton v-for="index in 8" :key="index" height="15rem" border-radius="1rem" />
    </div>

    <div v-else-if="products.length === 0" class="empty">
      <i class="pi pi-search" />
      <p>No encontramos productos con esos filtros.</p>
    </div>

    <div v-else class="product-grid">
      <article v-for="product in products" :key="product.id" class="product-card">
        <span class="product-category">
          {{ categoryNames.get(product.categoryId) ?? 'Producto' }}
        </span>
        <h3 class="product-name">{{ product.name }}</h3>
        <p class="product-description">{{ product.description ?? 'Sin descripción.' }}</p>
        <p class="product-sku">SKU {{ product.sku }}</p>
        <div class="product-footer">
          <span class="product-price">{{ formatCurrency(product.price) }}</span>
          <Button
            :label="
              cart.quantityOf(product.id)
                ? `En carrito (${cart.quantityOf(product.id)})`
                : 'Agregar'
            "
            :icon="cart.quantityOf(product.id) ? 'pi pi-check' : 'pi pi-cart-plus'"
            size="small"
            :outlined="cart.quantityOf(product.id) > 0"
            @click="addToCart(product)"
          />
        </div>
      </article>
    </div>

    <Paginator
      v-if="totalRecords > PAGE_SIZE"
      :first="first"
      :rows="PAGE_SIZE"
      :total-records="totalRecords"
      template="PrevPageLink PageLinks NextPageLink"
      class="rounded-2xl"
      @page="onPage"
    />

    <CartDrawer
      v-model:visible="cartVisible"
      :has-profile="hasProfile"
      :has-active-period="currentPeriod !== null"
    />
  </section>
</template>

<style scoped>
.shop {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.promo-banner {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.1rem 1.4rem;
  border-radius: 1rem;
  background: linear-gradient(120deg, #00321a, #006935 60%, #8cc63f);
  color: #fff;
  box-shadow: 0 12px 24px -12px rgb(0 50 26 / 0.6);
}

.promo-icon {
  display: grid;
  width: 2.75rem;
  height: 2.75rem;
  flex-shrink: 0;
  place-items: center;
  border: 2px solid #8cc63f;
  border-radius: 9999px;
  background: rgb(255 255 255 / 0.12);
}

.promo-title {
  font-size: 1.05rem;
  font-weight: 700;
}

.promo-text {
  color: rgb(255 255 255 / 0.85);
  font-size: 0.875rem;
}

.toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem;
  border-radius: 1rem;
  background: #fff;
  box-shadow: 0 1px 3px rgb(0 0 0 / 0.08);
}

.toolbar-search {
  min-width: 14rem;
  flex: 1;
}

.toolbar-category {
  width: 14rem;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(15rem, 1fr));
  gap: 1rem;
}

.product-card {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
  padding: 1.25rem;
  border: 1px solid var(--p-surface-200);
  border-radius: 1rem;
  background: #fff;
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease;
}

.product-card:hover {
  box-shadow: 0 16px 30px -18px rgb(0 50 26 / 0.55);
  transform: translateY(-3px);
}

.product-category {
  align-self: flex-start;
  padding: 0.15rem 0.6rem;
  border-radius: 9999px;
  background: rgb(140 198 63 / 0.18);
  color: var(--p-primary-800);
  font-size: 0.7rem;
  font-weight: 600;
  letter-spacing: 0.04em;
  text-transform: uppercase;
}

.product-name {
  color: var(--p-surface-800);
  font-size: 1.05rem;
  font-weight: 700;
}

.product-description {
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  color: var(--p-surface-500);
  font-size: 0.85rem;
  line-clamp: 2;
}

.product-sku {
  color: var(--p-surface-400);
  font-size: 0.75rem;
}

.product-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  margin-top: auto;
  padding-top: 0.75rem;
}

.product-price {
  color: var(--p-primary-800);
  font-size: 1.15rem;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  padding: 3rem;
  border-radius: 1rem;
  background: #fff;
  color: var(--p-surface-500);
}

.empty .pi {
  color: var(--p-primary-600);
  font-size: 2rem;
}
</style>
