import { createRouter, createWebHistory } from 'vue-router'

import { useAuthStore } from '@/modules/auth/store/auth.store'
import AppLayout from '@/modules/common/layout/AppLayout.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/modules/auth/views/LoginView.vue'),
      meta: { public: true },
    },
    {
      path: '/registro',
      name: 'register',
      component: () => import('@/modules/auth/views/RegisterView.vue'),
      meta: { title: 'Crear cuenta', public: true },
    },
    {
      path: '/',
      component: AppLayout,
      children: [
        {
          path: '',
          name: 'home',
          component: () => import('@/modules/home/views/HomeView.vue'),
          meta: { title: 'Inicio' },
        },
        {
          path: 'tienda',
          name: 'shop',
          component: () => import('@/modules/shop/views/ShopView.vue'),
          meta: { title: 'Catálogo' },
        },
        {
          path: 'mis-pedidos',
          name: 'my-orders',
          component: () => import('@/modules/orders/views/MyOrdersView.vue'),
          meta: { title: 'Mis pedidos' },
        },
        {
          path: 'mi-perfil',
          name: 'my-profile',
          component: () => import('@/modules/customers/views/ProfileView.vue'),
          meta: { title: 'Mi perfil' },
        },
        {
          path: 'admin/categorias',
          name: 'categories',
          component: () => import('@/modules/catalog/views/CategoriesView.vue'),
          meta: { title: 'Categorías', adminOnly: true },
        },
        {
          path: 'admin/productos',
          name: 'products',
          component: () => import('@/modules/catalog/views/ProductsView.vue'),
          meta: { title: 'Productos', adminOnly: true },
        },
        {
          path: 'admin/inventario',
          name: 'inventory',
          component: () => import('@/modules/inventory/views/InventoryView.vue'),
          meta: { title: 'Inventario', adminOnly: true },
        },
        {
          path: 'admin/promociones',
          name: 'promotions',
          component: () => import('@/modules/promotions/views/PromotionsView.vue'),
          meta: { title: 'Promociones', adminOnly: true },
        },
        {
          path: 'admin/pedidos',
          name: 'orders',
          component: () => import('@/modules/orders/views/OrdersView.vue'),
          meta: { title: 'Pedidos', adminOnly: true },
        },
        {
          path: 'admin/usuarios',
          name: 'users',
          component: () => import('@/modules/users/views/UsersView.vue'),
          meta: { title: 'Usuarios', adminOnly: true },
        },
        {
          path: 'admin/reportes',
          name: 'reports',
          component: () => import('@/modules/reports/views/ReportsView.vue'),
          meta: { title: 'Reportes', adminOnly: true },
        },
        {
          path: 'admin/auditoria',
          name: 'audit',
          component: () => import('@/modules/audit/views/AuditView.vue'),
          meta: { title: 'Auditoría', adminOnly: true },
        },
      ],
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: { name: 'home' },
    },
  ],
})

router.beforeEach((to) => {
  const authStore = useAuthStore()
  if (!to.meta.public && !authStore.isAuthenticated) {
    return { name: 'login' }
  }
  if ((to.name === 'login' || to.name === 'register') && authStore.isAuthenticated) {
    return { name: 'home' }
  }
  if (to.meta.adminOnly && !authStore.isAdmin) {
    return { name: 'home' }
  }
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} · E-commerce PRT-209` : 'E-commerce PRT-209'
})

export default router
