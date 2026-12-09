# Frontend · E-commerce PRT-209

Aplicación web en Vue 3 + TypeScript para clientes y administradores del e-commerce. La documentación completa del proyecto está en el [README principal](../README.md).

## Comandos

| Comando | Qué hace |
|---|---|
| `pnpm install` | Instala las dependencias |
| `pnpm dev` | Servidor de desarrollo en http://localhost:5173 con proxy de `/api` hacia http://localhost:8080 |
| `pnpm build` | Verificación de tipos y compilación de producción en `dist/` |
| `pnpm test` | Pruebas unitarias con Vitest |
| `pnpm test:coverage` | Pruebas con reporte de cobertura en `coverage/` |
| `pnpm check` | oxlint, ESLint y verificación de tipos con vue-tsc |

## Estructura

| Carpeta | Contenido |
|---|---|
| `src/modules/<módulo>/views` | Pantallas enrutadas |
| `src/modules/<módulo>/components` | Componentes del módulo |
| `src/modules/<módulo>/api` | Llamadas a la API con Axios |
| `src/modules/<módulo>/store` | Stores de Pinia |
| `src/modules/<módulo>/types` | Tipos e interfaces |
| `src/modules/common` | Cliente HTTP, manejo de errores, layout con encabezado y carrusel, utilidades compartidas |
| `src/modules/common/theme` | Preset de PrimeVue con los temas oscuro y claro, y store que guarda el tema elegido |
| `src/modules/notifications` | Campana de notificaciones con los pendientes según el rol |
| `src/router` | Rutas y guardas de autenticación y rol |
