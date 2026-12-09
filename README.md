# E-commerce · Prueba técnica PRT-209

Servicio de e-commerce para gestionar catálogo, inventario, clientes, pedidos y promociones, con una API REST en Spring Boot y una aplicación web en Vue 3.

## Contenido

- [Funcionalidades](#funcionalidades)
- [Tecnologías](#tecnologías)
- [Arquitectura](#arquitectura)
- [Interfaz](#interfaz)
- [Estructura del repositorio](#estructura-del-repositorio)
- [Requisitos](#requisitos)
- [Puesta en marcha local](#puesta-en-marcha-local)
- [Pruebas y calidad](#pruebas-y-calidad)
- [API](#api)
- [Reglas de negocio](#reglas-de-negocio)
- [Documentación adicional](#documentación-adicional)
- [Versionamiento](#versionamiento)

## Funcionalidades

| Módulo | Cliente | Administrador |
|---|---|---|
| Autenticación | Registro, inicio de sesión con JWT | Igual que el cliente |
| Catálogo | Consulta de productos con filtros y paginación | Crear, editar, activar y desactivar categorías y productos |
| Inventario | — | Entradas, salidas, ajustes, stock mínimo, alertas de stock bajo y movimientos |
| Clientes | Registro y edición de su perfil | — |
| Pedidos | Carrito, crear, pagar y cancelar sus pedidos | Consultar todos los pedidos y cancelar pedidos pagados |
| Promociones | Ver el periodo de descuento vigente | Crear y desactivar periodos de descuento |
| Usuarios | — | Crear, editar, activar y desactivar usuarios y asignar roles |
| Reportes | — | Productos más vendidos, clientes frecuentes y productos activos |
| Auditoría | — | Consulta de eventos con detalle de valores en JSON |
| Notificaciones | Sus pedidos pendientes de pago y la promoción vigente | Pedidos pendientes de todos los clientes, productos con stock bajo y la promoción vigente |
| Interfaz | Tema oscuro o claro, con la preferencia guardada en el navegador | Igual que el cliente |

## Tecnologías

| Capa | Tecnología |
|---|---|
| Backend | Java 25, Spring Boot 4.2, Spring Security (JWT), Spring Data JPA, Hibernate 7, Querydsl, Flyway |
| Documentación de la API | springdoc-openapi con Scalar |
| Base de datos | SQL Server |
| Frontend | Vue 3.5, TypeScript, Vite, Pinia, Vue Router, PrimeVue 4, Tailwind CSS 4, Axios |
| Pruebas | JUnit 5 y Mockito (backend), Vitest y Vue Test Utils (frontend) |
| Calidad | PMD 7 y JaCoCo (backend), ESLint, oxlint y vue-tsc (frontend) |
| Construcción | Maven multi-módulo con wrapper, pnpm |

## Arquitectura

El backend sigue Clean Architecture en cuatro módulos Maven. Las dependencias apuntan hacia el dominio: el dominio no conoce a Spring ni a la base de datos.

```mermaid
flowchart LR
    web[Frontend Vue] -->|HTTP /api + JWT| api
    subgraph backend[Backend Spring Boot]
        api[api<br/>controladores, seguridad, configuración]
        app[application<br/>casos de uso, DTO, puertos]
        infra[infrastructure<br/>JPA, repositorios, Flyway]
        dom[domain<br/>entidades y reglas de negocio]
        api --> app
        api --> infra
        infra --> app
        app --> dom
        infra --> dom
    end
    infra --> db[(SQL Server<br/>EcommerceDb)]
```

| Módulo | Responsabilidad |
|---|---|
| `domain` | Entidades, objetos de valor, reglas de negocio y excepciones de dominio |
| `application` | Servicios de casos de uso, DTO, mapeos e interfaces de repositorio |
| `infrastructure` | Entidades JPA con restricciones estándar de Jakarta Persistence (`@CheckConstraint`), implementación de repositorios (escritura con Spring Data JPA y consultas con Querydsl) y migraciones Flyway |
| `api` | Controladores REST, seguridad JWT, manejo global de errores y arranque de la aplicación |

El frontend se organiza por módulos funcionales en `frontend/src/modules` (`auth`, `catalog`, `inventory`, `shop`, `orders`, `customers`, `promotions`, `users`, `reports`, `audit`, `master`, `notifications`, `home`, `common`). Cada módulo agrupa sus vistas, componentes, servicios de API, tipos y stores de Pinia.

Los diagramas de modelo entidad-relación, arquitectura y clases están en [docs/diagramas](docs/diagramas) (formato draw.io).

## Interfaz

| Elemento | Descripción |
|---|---|
| Encabezado | Tarjeta con el logo y el usuario. Al hacer clic en el usuario se abre un menú con Mi perfil, Mis pedidos, cambio de tema y Cerrar sesión |
| Navegación | Carrusel 3D con las opciones permitidas para el rol. Se gira con la rueda del mouse, arrastrando o con clic, y vuelve solo a la pantalla activa |
| Notificaciones | Campana con contador. Abre un panel con los pendientes agrupados por tipo; cada uno lleva a su pantalla. Se actualiza al abrirla, cada minuto y con el botón de actualizar |
| Temas | Oscuro futurista (predeterminado) y claro empresarial. Se cambian con el botón del encabezado o desde el menú del usuario. El inicio de sesión y el registro conservan siempre su diseño propio |
| Accesibilidad | Las animaciones se desactivan si el sistema tiene activada la opción de reducir movimiento |

Los temas se definen sobre el preset de PrimeVue en [corporatePreset.ts](frontend/src/modules/common/theme/corporatePreset.ts) y con variables CSS en [main.css](frontend/src/assets/main.css). Los componentes de PrimeVue (tablas, diálogos, formularios, menús y avisos) cambian de tema automáticamente.

## Estructura del repositorio

| Carpeta | Contenido |
|---|---|
| `backend/` | API REST en Spring Boot (módulos `domain`, `application`, `infrastructure`, `api`) |
| `frontend/` | Aplicación web en Vue 3 |
| `database/` | Scripts SQL de creación de la base, datos maestros y asignación del administrador |
| `docs/` | Guía de pruebas y diagramas |

## Requisitos

| Componente | Versión |
|---|---|
| Java (JDK) | 25 |
| Maven | No se instala: se usa el wrapper `mvnw` incluido |
| Node.js | 22.18 o superior (o 24.12 o superior) |
| pnpm | 10 o superior |
| SQL Server | 2019 o superior, en `localhost:1433` |

## Puesta en marcha local

### 1. Base de datos

1. Abrir [database/1_Creacion_Base_de_Datos.sql](database/1_Creacion_Base_de_Datos.sql), reemplazar `<CONTRASEÑA>` por una contraseña propia y ejecutarlo con un usuario administrador de SQL Server. Crea la base `EcommerceDb` y el login `ecommerce_app`.
2. Iniciar el backend una vez (paso 3) para que Flyway cree las tablas.
3. Ejecutar [database/DatosMaestros.sql](database/DatosMaestros.sql) sobre `EcommerceDb`. Carga roles, tipos de documento, estados de pedido, tipos de movimiento, tipos de descuento y parámetros del sistema. Se puede ejecutar varias veces sin duplicar datos.

### 2. Variables de entorno

Los secretos no se guardan en el repositorio. Se definen como variables de entorno del usuario:

| Variable | Descripción |
|---|---|
| `DB_USERNAME` | Usuario de la base de datos. Por defecto `ecommerce_app` |
| `DB_PASSWORD` | Contraseña definida en el paso 1 |
| `JWT_SECRET` | Clave para firmar los tokens. Mínimo 32 caracteres |

En PowerShell:

```powershell
[Environment]::SetEnvironmentVariable('DB_USERNAME', 'ecommerce_app', 'User')
[Environment]::SetEnvironmentVariable('DB_PASSWORD', '<contraseña>', 'User')
[Environment]::SetEnvironmentVariable('JWT_SECRET', '<secreto de al menos 32 caracteres>', 'User')
```

Después de definirlas hay que abrir una terminal nueva.

### 3. Backend

```powershell
cd backend
.\mvnw -pl api -am spring-boot:run
```

| URL | Uso |
|---|---|
| http://localhost:8080/api/health | Verificación de que la API está arriba |
| http://localhost:8080/scalar | Documentación interactiva de la API |

### 4. Frontend

```powershell
cd frontend
pnpm install
pnpm dev
```

La aplicación queda en http://localhost:5173. Vite redirige las llamadas a `/api` hacia el backend en el puerto 8080.

### 5. Usuario administrador

Por seguridad no existe un administrador con contraseña precargada.

1. En la pantalla **Crear cuenta** registrar el correo `admin@ecommerce.com` con una contraseña propia.
2. Ejecutar [database/AsignarAdministrador.sql](database/AsignarAdministrador.sql), que le asigna el rol `ADMIN`.
3. Cerrar sesión y volver a entrar para que el token incluya el nuevo rol.

## Pruebas y calidad

### Backend

| Comando (desde `backend/`) | Qué hace |
|---|---|
| `.\mvnw test` | Ejecuta las 99 pruebas unitarias |
| `.\mvnw verify` | Pruebas, reporte de cobertura JaCoCo y análisis estático PMD. Falla si PMD encuentra violaciones |

Los reportes de cobertura quedan en `backend/<módulo>/target/site/jacoco/index.html`. Las reglas de PMD están en [backend/pmd-ruleset.xml](backend/pmd-ruleset.xml).

### Frontend

| Comando (desde `frontend/`) | Qué hace |
|---|---|
| `pnpm test` | Ejecuta las 48 pruebas unitarias con Vitest |
| `pnpm test:coverage` | Pruebas con reporte de cobertura en `frontend/coverage/index.html` |
| `pnpm check` | Análisis estático con oxlint y ESLint, y verificación de tipos con vue-tsc |
| `pnpm build` | Verificación de tipos y compilación de producción en `frontend/dist` |

Las pruebas cubren los stores de autenticación, carrito y tema, el manejo de errores HTTP, utilidades de formato, tipos con lógica de estados, la construcción de notificaciones y el componente de ranking de reportes.

## API

Todas las rutas empiezan por `/api`. Salvo `/api/health`, registro e inicio de sesión, todas requieren el encabezado `Authorization: Bearer <token>`.

| Ruta base | Recurso | Acceso |
|---|---|---|
| `/api/health` | Estado de la API | Público |
| `/api/security/user` | Registro (`/signup`) e inicio de sesión (`/signin`) | Público |
| `/api/security/users`, `/api/security/roles` | Usuarios y roles | Administrador |
| `/api/catalog/categories`, `/api/catalog/products` | Catálogo | Consulta: autenticado. Escritura: administrador |
| `/api/inventory` | Inventario y movimientos | Administrador |
| `/api/master/document-types` | Tipos de documento | Autenticado |
| `/api/sales/customers` | Perfil del cliente (`/me`) | Autenticado |
| `/api/sales/orders` | Pedidos propios (`/me`) y de todos los clientes | `/me`: autenticado. Resto: administrador |
| `/api/promotions/discount-periods` | Periodos de descuento | Vigente (`/current`): autenticado. Resto: administrador |
| `/api/reports` | Reportes | Administrador |
| `/api/audit/logs` | Auditoría | Administrador |

Todas las respuestas comparten el mismo formato:

```json
{
  "message": "Operación realizada",
  "statusCode": 200,
  "response": {},
  "success": true,
  "timestamp": "2026-12-08T10:00:00"
}
```

## Reglas de negocio

- La contraseña tiene mínimo 8 caracteres y al menos un carácter especial. Correo y nombre de usuario son únicos.
- Tras 5 intentos fallidos de inicio de sesión la cuenta se bloquea 15 minutos (configurable en parámetros del sistema).
- El cliente debe registrar su perfil antes de crear pedidos.
- Un pedido tiene entre 1 y 50 productos distintos, con cantidades de 1 a 1.000 por producto.
- El stock se valida al crear el pedido y se descuenta al pagarlo. Si el administrador cancela un pedido pagado, el stock se devuelve.
- Estados del pedido: Pendiente → Pagado, o Pendiente → Cancelado.
- Descuentos, calculados sobre el subtotal y acumulables:

| Descuento | Porcentaje | Condición |
|---|---|---|
| Rango de horario | 10 % | Existe un periodo de descuento vigente al crear el pedido |
| Pedido aleatorio | 50 % | Periodo vigente y pedido marcado como aleatorio |
| Cliente frecuente | 5 % | El cliente tiene 5 o más pedidos pagados |

- Solo puede existir un periodo de descuento activo en un mismo rango de fechas.

## Documentación adicional

| Documento | Contenido |
|---|---|
| [docs/GUIA_DE_PRUEBAS.md](docs/GUIA_DE_PRUEBAS.md) | Casos de prueba del frontend y del backend, escenario de punta a punta y plantilla de resultados. Es la versión vigente |
| [docs/Guia_de_pruebas_PRT-209.docx](docs/Guia_de_pruebas_PRT-209.docx) | Versión anterior de la guía en formato Word, sin los casos de encabezado, temas y notificaciones (FE-UI) |
| [docs/diagramas](docs/diagramas) | Modelo entidad-relación, arquitectura y diagrama de clases |

## Versionamiento

El repositorio usa una rama `main` con commits en formato [Conventional Commits](https://www.conventionalcommits.org/es/v1.0.0/) (`feat`, `fix`, `test`, `build`, `docs`, etc.). Las versiones se marcan con etiquetas siguiendo [versionamiento semántico](https://semver.org/lang/es/).
