export interface MenuItem {
  label: string
  icon: string
  routeName: string
}

export interface MenuSection {
  title: string
  icon: string
  adminOnly: boolean
  items: MenuItem[]
}

export const menuSections: MenuSection[] = [
  {
    title: 'Tienda',
    icon: 'pi pi-shopping-cart',
    adminOnly: false,
    items: [
      { label: 'Inicio', icon: 'pi pi-home', routeName: 'home' },
      { label: 'Catálogo', icon: 'pi pi-shop', routeName: 'shop' },
      { label: 'Mis pedidos', icon: 'pi pi-shopping-bag', routeName: 'my-orders' },
      { label: 'Mi perfil', icon: 'pi pi-id-card', routeName: 'my-profile' },
    ],
  },
  {
    title: 'Administración',
    icon: 'pi pi-cog',
    adminOnly: true,
    items: [
      { label: 'Categorías', icon: 'pi pi-tags', routeName: 'categories' },
      { label: 'Productos', icon: 'pi pi-box', routeName: 'products' },
      { label: 'Inventario', icon: 'pi pi-warehouse', routeName: 'inventory' },
      { label: 'Promociones', icon: 'pi pi-percentage', routeName: 'promotions' },
      { label: 'Pedidos', icon: 'pi pi-receipt', routeName: 'orders' },
      { label: 'Usuarios', icon: 'pi pi-users', routeName: 'users' },
      { label: 'Reportes', icon: 'pi pi-chart-bar', routeName: 'reports' },
      { label: 'Auditoría', icon: 'pi pi-history', routeName: 'audit' },
    ],
  },
]
