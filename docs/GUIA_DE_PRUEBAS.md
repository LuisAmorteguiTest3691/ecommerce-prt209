# Guía de pruebas · E-commerce PRT-209

Esta guía permite a cualquier persona verificar, paso a paso, que el backend (Spring Boot) y el frontend (Vue 3) cumplen las reglas de negocio. Cada caso indica qué hacer, con qué datos y qué resultado esperar.

- **Frontend:** se prueba desde el navegador en http://localhost:5173, como cliente y como administrador.
- **Backend:** se prueba con Scalar, la documentación interactiva de la API, en http://localhost:8080/scalar.
- **Fuera de alcance:** pruebas de carga, seguridad avanzada (pentesting) y despliegue en nube.

Cada caso tiene un identificador (por ejemplo `FE-AUTH-01`) para reportar el resultado en la [plantilla del final](#registro-de-resultados). Si un resultado no coincide con lo esperado, se registra como defecto con una captura de pantalla.

## Contenido

- [Preparación del ambiente](#preparación-del-ambiente)
- [Reglas de negocio a verificar](#reglas-de-negocio-a-verificar)
- [Casos de prueba del frontend](#casos-de-prueba-del-frontend)
- [Casos de prueba del backend (Scalar)](#casos-de-prueba-del-backend-scalar)
- [Escenario integral de punta a punta](#escenario-integral-de-punta-a-punta)
- [Registro de resultados](#registro-de-resultados)

## Preparación del ambiente

El ambiente está listo cuando el backend responde en el puerto 8080, el frontend en el 5173 y existen un usuario administrador y uno cliente. El detalle de instalación está en el [README](../README.md#puesta-en-marcha-local).

### Requisitos

| Componente | Versión / dato |
|---|---|
| Java | 25 |
| Maven | Incluido (wrapper `mvnw`) |
| Node.js + pnpm | Node 22.18 o superior, pnpm |
| SQL Server | Base `EcommerceDb` en `localhost:1433` |
| Navegador | Chrome o Edge actualizado |

### Pasos

1. Crear la base de datos con `database/1_Creacion_Base_de_Datos.sql` y cargar `database/DatosMaestros.sql` (tipos de documento, estados, tipos de descuento).
2. Definir las variables de entorno del usuario de Windows: `DB_USERNAME`, `DB_PASSWORD` y `JWT_SECRET`. Sus valores no se guardan en el repositorio.
3. Levantar el backend desde `backend/`: `./mvnw -pl api -am spring-boot:run`. Flyway valida el esquema al iniciar.
4. Verificar el backend: abrir http://localhost:8080/api/health (debe responder OK) y http://localhost:8080/scalar.
5. Levantar el frontend desde `frontend/`: `pnpm install` y luego `pnpm dev`. Abrir http://localhost:5173. Las llamadas a `/api` se redirigen al backend automáticamente.
6. Crear el administrador: registrarse en la pantalla **Crear cuenta** con el correo `admin@ecommerce.com` y ejecutar `database/AsignarAdministrador.sql`, que le asigna el rol `ADMIN`.
7. Cerrar sesión y volver a entrar con el administrador para que el token incluya el nuevo rol.

### Usuarios de prueba sugeridos

| Rol | Correo | Contraseña | Cómo se crea |
|---|---|---|---|
| Administrador | admin@ecommerce.com | La que elija el probador | Registro + script `AsignarAdministrador.sql` |
| Cliente 1 | cliente1@correo.com | Cliente#2026 | Pantalla Crear cuenta (caso FE-AUTH-04) |
| Cliente 2 | cliente2@correo.com | Cliente#2026 | Pantalla Crear cuenta |

> **Cómo autenticarse en Scalar:** ejecutar `POST /api/security/user/signin` con correo y contraseña, copiar el valor `response.token` de la respuesta y pegarlo en la sección **Authentication** (Bearer). Scalar lo recuerda entre recargas. El token vence a los 60 minutos.

## Reglas de negocio a verificar

Los casos de prueba confirman estas reglas. Si alguna falla, el defecto es de severidad alta.

### Roles y acceso

| Recurso | Cliente (CUSTOMER) | Administrador (ADMIN) |
|---|---|---|
| Registro e inicio de sesión | Público | Público |
| Consultar catálogo (GET) | Sí | Sí |
| Crear o editar categorías y productos | No (403) | Sí |
| Inventario, promociones, usuarios, reportes, auditoría | No (403) | Sí |
| Periodo de descuento vigente | Sí | Sí |
| Su perfil y sus pedidos (`/me`) | Sí | Sí |
| Pedidos de todos los clientes | No (403) | Sí |

### Seguridad de la cuenta

- La contraseña debe tener mínimo 8 caracteres y al menos un carácter especial.
- Correo y nombre de usuario son únicos.
- Tras 5 intentos fallidos la cuenta se bloquea 15 minutos (valores por defecto, configurables en parámetros del sistema).
- Un usuario inactivo no puede iniciar sesión. El administrador no puede desactivarse ni quitarse el rol `ADMIN` a sí mismo.

### Descuentos

Todos se calculan sobre el subtotal y se suman.

| Descuento | Porcentaje | Se aplica cuando |
|---|---|---|
| Rango de horario | 10 % | Hay un periodo de descuento vigente al crear el pedido |
| Pedido aleatorio | 50 % | Hay periodo vigente y el pedido se marca como aleatorio |
| Cliente frecuente | 5 % | El cliente ya tiene 5 o más pedidos pagados (no requiere periodo) |

Ejemplo: un pedido aleatorio de $ 129.900 con periodo vigente tiene 10 % + 50 % = $ 77.940 de descuento y un total de $ 51.960.

### Pedidos e inventario

- Para crear pedidos el cliente debe registrar antes sus datos en **Mi perfil**.
- Un pedido tiene entre 1 y 50 productos distintos, sin repetir producto, con cantidades de 1 a 1.000.
- Al crear el pedido se valida el stock; el inventario se descuenta solo al pagarlo.
- Estados: Pendiente → Pagado, o Pendiente → Cancelado. El cliente solo paga o cancela pedidos pendientes.
- El administrador puede cancelar un pedido pagado; en ese caso los productos regresan al inventario.
- Solo puede existir un periodo de descuento activo en un mismo rango de fechas.

## Casos de prueba del frontend

Se ejecutan en orden en http://localhost:5173: cada módulo deja los datos que usa el siguiente. Los mensajes de éxito y error aparecen como avisos en la esquina superior derecha.

### Autenticación

| ID | Pasos | Resultado esperado |
|---|---|---|
| FE-AUTH-01 | En el login, clic en **Crear cuenta** y luego en **Crear cuenta** sin llenar nada | Mensaje rojo bajo los 4 campos; no se envía nada al servidor |
| FE-AUTH-02 | Contraseña `abcdefgh` | "La contraseña debe contener al menos un carácter especial." |
| FE-AUTH-03 | Confirmación distinta de la contraseña | "Las contraseñas no coinciden." |
| FE-AUTH-04 | Registrar cliente1 / cliente1@correo.com / Cliente#2026 | Aviso "Cuenta creada"; entra automáticamente al Inicio con el menú Inicio, Catálogo, Mis pedidos y Mi perfil |
| FE-AUTH-05 | Repetir el registro con el mismo correo | Aviso rojo "El correo ya está registrado" |
| FE-AUTH-06 | Con sesión abierta, escribir `/registro` y `/admin/productos` en la barra de direcciones | Ambos redirigen al Inicio |
| FE-AUTH-07 | Cerrar sesión y entrar con contraseña incorrecta | Aviso "Contraseña incorrecta" |
| FE-AUTH-08 | Entrar con un correo que no existe | Aviso "Usuario no registrado" |
| FE-AUTH-09 | Con cliente2, fallar la contraseña 5 veces seguidas | En el siguiente intento: "El usuario está bloqueado temporalmente…", aunque la contraseña sea correcta |

### Mi perfil (cliente)

| ID | Pasos | Resultado esperado |
|---|---|---|
| FE-PER-01 | Con cliente1, abrir **Mi perfil** | Etiqueta "Perfil pendiente" y aviso azul para completar los datos |
| FE-PER-02 | Clic en **Registrar mis datos** sin llenar | Errores en tipo de documento, número, nombres y apellidos |
| FE-PER-03 | Llenar Cédula de ciudadanía, 1020304050, Ana María, Gómez Ruiz, 3001234567, Calle 10 # 20-30 y guardar | "Datos de cliente registrados exitosamente"; etiqueta "Perfil completo"; iniciales AM; el botón cambia a **Guardar cambios** |
| FE-PER-04 | Recargar (F5) y cambiar el teléfono | Los datos persisten; aviso de actualización exitosa |
| FE-PER-05 | Con cliente2, registrar el mismo documento 1020304050 | Aviso "Ya existe un cliente con ese documento" |

### Catálogo y carrito (cliente)

| ID | Pasos | Resultado esperado |
|---|---|---|
| FE-CAT-01 | Abrir **Catálogo** con un periodo de descuento vigente | Franja verde con el nombre y la fecha final del periodo; tarjetas de productos activos |
| FE-CAT-02 | Escribir parte de un nombre en el buscador; luego elegir una categoría | La lista se filtra; con filtros sin resultados aparece "No encontramos productos…" |
| FE-CAT-03 | Con un cliente sin perfil, abrir el catálogo y el carrito | Aviso amarillo con enlace a Mi perfil; **Confirmar pedido** deshabilitado |
| FE-CAT-04 | Clic en **Agregar** dos veces sobre el mismo producto | El botón cambia a "En carrito (2)"; el contador del botón **Carrito** suma 2 |
| FE-CAT-05 | Abrir el carrito, cambiar cantidades con + / − y quitar un producto | Totales por línea y subtotal se recalculan; el producto desaparece |
| FE-CAT-06 | Cerrar sesión y volver a entrar con el mismo cliente | El carrito conserva sus productos |
| FE-CAT-07 | Confirmar un pedido normal con 1 balón ($ 129.900) | Aviso con número de pedido; redirige a Mis pedidos; el carrito queda vacío |
| FE-CAT-08 | Confirmar otro pedido igual con **Pedido aleatorio** encendido | Pedido con "Aleatorio: Sí" y total $ 51.960 |
| FE-CAT-09 | Pedir una cantidad mayor al stock disponible | Aviso rojo "Stock insuficiente para el producto…"; el carrito no se vacía |

### Mis pedidos (cliente)

| ID | Pasos | Resultado esperado |
|---|---|---|
| FE-PED-01 | Abrir **Mis pedidos** | Tarjetas con número de pedidos, pendientes y valor por pagar; tabla del más reciente al más antiguo |
| FE-PED-02 | Clic en el ojo del pedido de FE-CAT-08 | Panel con productos, descuentos "Descuento por rango de horario" (10 %) y "Descuento por pedido aleatorio" (50 %), subtotal, descuentos y total |
| FE-PED-03 | Pagar el pedido de FE-CAT-07 y confirmar | El estado cambia a Pagado; el valor por pagar baja |
| FE-PED-04 | Cancelar un pedido pendiente | Estado Cancelado; los botones pagar y cancelar quedan deshabilitados |
| FE-PED-05 | Filtrar la columna Estado por Pagado | Solo se ven pedidos pagados |

### Administración

Entrar como `admin@ecommerce.com`. El menú muestra además Categorías, Productos, Inventario, Promociones, Pedidos, Usuarios, Reportes y Auditoría.

| ID | Módulo | Pasos | Resultado esperado |
|---|---|---|---|
| FE-ADM-01 | Categorías | Crear una categoría con un código ya existente | Aviso "Ya existe una categoría con el código…" |
| FE-ADM-02 | Categorías | Desactivar una categoría | Estado Inactivo; ya no aparece en el filtro del catálogo del cliente |
| FE-ADM-03 | Productos | Crear un producto con SKU duplicado | Aviso "Ya existe un producto con el SKU…" |
| FE-ADM-04 | Productos | Desactivar un producto | Desaparece del catálogo del cliente |
| FE-ADM-05 | Inventario | Abrir el panel de un producto y registrar una entrada de 10 unidades | El stock actual sube 10; el movimiento aparece en la tabla |
| FE-ADM-06 | Inventario | Registrar una salida mayor al stock | Error de stock insuficiente; el stock no cambia |
| FE-ADM-07 | Inventario | Ajustar el stock a la misma cantidad actual | Aviso "El inventario ya tiene la cantidad…" |
| FE-ADM-08 | Inventario | Fijar el stock mínimo por encima del stock actual | El producto aparece en el aviso amarillo de stock bajo |
| FE-ADM-09 | Promociones | Crear un periodo cuyas fechas se crucen con el vigente | Aviso "Ya existe un periodo de descuento activo que se cruza…" |
| FE-ADM-10 | Promociones | Crear un periodo con fecha final anterior a la inicial | "La fecha final debe ser posterior a la inicial." |
| FE-ADM-11 | Pedidos | Ver el detalle del pedido pagado de cliente1 | Mismo detalle que ve el cliente |
| FE-ADM-12 | Pedidos | Cancelar el pedido pagado y revisar Inventario | La confirmación advierte la devolución; el stock del producto vuelve a subir |
| FE-ADM-13 | Usuarios | Crear un usuario con rol Cliente; editarlo; desactivarlo | Cada acción muestra aviso de éxito; el usuario inactivo no puede iniciar sesión |
| FE-ADM-14 | Usuarios | Intentar desactivar el propio usuario administrador | El botón está deshabilitado |
| FE-ADM-15 | Reportes | Abrir Reportes después de pagar pedidos | Ranking de productos más vendidos y de clientes frecuentes (solo pedidos pagados); tabla de productos activos con stock |
| FE-ADM-16 | Auditoría | Filtrar Entidad = Pedido y abrir el detalle de un registro | Solo eventos de pedidos; el detalle muestra fecha, usuario, acción y valores en JSON |

### Encabezado, temas y notificaciones

| ID | Pasos | Resultado esperado |
|---|---|---|
| FE-UI-01 | Con cualquier usuario, clic en la tarjeta del usuario del encabezado | Se abre un menú con el nombre, el rol, Mi perfil, Mis pedidos, cambio de tema y Cerrar sesión (en rojo) |
| FE-UI-02 | Elegir **Cerrar sesión** en ese menú | Vuelve al login y la sesión queda cerrada |
| FE-UI-03 | Girar el carrusel con la rueda del mouse o arrastrando, sin hacer clic, y esperar unos segundos | El carrusel vuelve solo a la pantalla activa |
| FE-UI-04 | Clic en el botón de sol del encabezado | Toda la aplicación pasa al tema claro; el botón cambia a una luna |
| FE-UI-05 | Recargar la página (F5) y luego cerrar sesión | El tema claro se conserva al recargar; el login y el registro mantienen su diseño propio con cualquier tema |
| FE-UI-06 | Con cliente1 y un pedido pendiente, abrir la campana | El contador coincide con los pendientes; aparecen el pedido pendiente de pago y la promoción vigente; clic en el pedido lleva a Mis pedidos |
| FE-UI-07 | Con el administrador y un producto con stock bajo (FE-ADM-08), abrir la campana | Aparecen las secciones Pedidos pendientes, Stock bajo y Promociones; clic en el producto lleva a Inventario |
| FE-UI-08 | Pagar o cancelar todos los pedidos pendientes, quitar el stock bajo y desactivar la promoción; abrir la campana y pulsar actualizar | Sin contador y con el mensaje "Estás al día, no tienes pendientes." |

## Casos de prueba del backend (Scalar)

Se ejecutan en http://localhost:8080/scalar. Toda respuesta tiene esta forma; se valida el código HTTP, `success` y el texto de `message`:

```json
{ "message": "...", "statusCode": 200, "response": {}, "success": true, "timestamp": "..." }
```

### Seguridad y autenticación

| ID | Petición | Token | Resultado esperado |
|---|---|---|---|
| BE-SEC-01 | `GET /api/health` | Ninguno | 200 |
| BE-SEC-02 | `GET /api/catalog/products` | Ninguno | 401 |
| BE-SEC-03 | `POST /api/security/user/signup` con `{"userName":"cliente3","email":"cliente3@correo.com","password":"Cliente#2026","passwordConfirm":"Cliente#2026"}` | Ninguno | 201 "Usuario registrado exitosamente", `response: true` |
| BE-SEC-04 | Mismo signup con `password` = `abc` | Ninguno | 400 con "El campo Password debe tener al menos 8 caracteres." |
| BE-SEC-05 | `POST /api/security/user/signin` con `{"email":"cliente3@correo.com","password":"Cliente#2026"}` | Ninguno | 200 con `token`, `userName` y `roles: ["CUSTOMER"]` |
| BE-SEC-06 | Signin con contraseña incorrecta | Ninguno | 401 "Contraseña incorrecta" |
| BE-SEC-07 | `POST /api/catalog/categories` | Cliente | 403 |
| BE-SEC-08 | `GET /api/inventory/low-stock`, `GET /api/reports/active-products`, `GET /api/audit/logs` | Cliente | 403 en los tres |
| BE-SEC-09 | `GET /api/sales/orders` (todos los pedidos) | Cliente | 403 |
| BE-SEC-10 | Cualquier endpoint con un token alterado (cambiar un carácter) | Inválido | 401 |

### Catálogo (administrador)

| ID | Petición | Resultado esperado |
|---|---|---|
| BE-CAT-01 | `POST /api/catalog/categories` con `{"code":"JUG","name":"Juguetes","description":null}` | 201 con la categoría creada |
| BE-CAT-02 | Repetir BE-CAT-01 | 400 "Ya existe una categoría con el código JUG" |
| BE-CAT-03 | `POST /api/catalog/products` con `{"sku":"JUG-001","categoryId":<id de JUG>,"name":"Rompecabezas 1000 piezas","description":null,"price":59900}` | 201 |
| BE-CAT-04 | `GET /api/catalog/products?name=rompe&active=true&page=0&size=10` | 200, página con el producto; `totalElements` = 1 |
| BE-CAT-05 | `PATCH /api/catalog/categories/{id}/deactivate` y luego crear un producto en esa categoría | 400 "La categoría está inactiva" |
| BE-CAT-06 | `GET /api/catalog/products/999999` | 404 "El producto no existe" |

### Inventario (administrador)

| ID | Petición | Resultado esperado |
|---|---|---|
| BE-INV-01 | `POST /api/inventory/entries` con `{"productId":<JUG-001>,"quantity":20,"reason":"Compra inicial"}` | 201; `GET /api/inventory/products/{id}` muestra 20 |
| BE-INV-02 | `POST /api/inventory/exits` con cantidad 999 | 400 "Stock insuficiente para el producto…"; el stock sigue en 20 |
| BE-INV-03 | `POST /api/inventory/adjustments` con `newQuantity` igual al stock actual | 400 "El inventario ya tiene la cantidad 20" |
| BE-INV-04 | `PATCH /api/inventory/products/{id}/min-stock` con un mínimo de 25 | 200; el producto aparece en `GET /api/inventory/low-stock` |
| BE-INV-05 | `GET /api/inventory/products/{id}/movements` | 200 con los movimientos del producto |

Cuerpos: entradas y salidas usan `{productId, quantity, reason}`; ajustes usan `{productId, newQuantity, reason}`; el stock mínimo usa `{minStock}`.

### Promociones (administrador)

| ID | Petición | Resultado esperado |
|---|---|---|
| BE-PRO-01 | `GET /api/promotions/discount-periods/current` (con token de cliente) | 200 con el periodo vigente, o `response: null` si no hay |
| BE-PRO-02 | `POST /api/promotions/discount-periods` con fechas que se cruzan con el vigente | 400 "Ya existe un periodo de descuento activo que se cruza con esas fechas" |
| BE-PRO-03 | `PATCH /api/promotions/discount-periods/{id}/deactivate` y repetir BE-PRO-01 | El periodo ya no es el vigente |

### Clientes y pedidos (cliente)

| ID | Petición | Resultado esperado |
|---|---|---|
| BE-PED-01 | Con cliente3, `GET /api/sales/customers/me` | 404 "Aún no has registrado tus datos de cliente" |
| BE-PED-02 | `POST /api/sales/orders/me` sin perfil | 400 "Debes registrar tus datos de cliente antes de crear un pedido" |
| BE-PED-03 | `GET /api/master/document-types` y `POST /api/sales/customers/me` con `{"documentTypeId":1,"documentNumber":"900800700","firstName":"Carlos","lastName":"Pérez","phone":null,"address":null}` | 201 "Datos de cliente registrados exitosamente" |
| BE-PED-04 | Repetir el POST de BE-PED-03 | 400 "Ya registraste tus datos de cliente" |
| BE-PED-05 | `POST /api/sales/orders/me` con `{"items":[],"randomOrder":false}` | 400 "Debes agregar al menos un producto al pedido." |
| BE-PED-06 | Pedido con el mismo `productId` dos veces | 400 "No puedes repetir un producto en el pedido" |
| BE-PED-07 | Pedido con `quantity` 0 o 1001 | 400 con el mensaje de cantidad |
| BE-PED-08 | Pedido con `{"items":[{"productId":<JUG-001>,"quantity":2}],"randomOrder":true}` y periodo vigente | 201, `status: PENDING`, subtotal 119.800, dos descuentos (10 % y 50 %), total 47.920 |
| BE-PED-09 | `PATCH /api/sales/orders/me/{id}/pay` | 200, `status: PAID`; el stock de JUG-001 baja 2 |
| BE-PED-10 | Repetir el pago | 400 "Solo se pueden pagar pedidos pendientes" |
| BE-PED-11 | Crear otro pedido y `PATCH /api/sales/orders/me/{id}/cancel` | 200, `status: CANCELLED`; el stock no cambia |
| BE-PED-12 | Con cliente1, `GET /api/sales/orders/me/{id}` de un pedido de cliente3 | 404 "El pedido no existe" |

### Administración de pedidos, usuarios, reportes y auditoría

| ID | Petición | Resultado esperado |
|---|---|---|
| BE-ADM-01 | `GET /api/sales/orders?statusId=2&page=0&size=10` | 200, solo pedidos pagados |
| BE-ADM-02 | `PATCH /api/sales/orders/{id}/cancel` sobre el pedido pagado de BE-PED-09 | 200, `CANCELLED`; el stock de JUG-001 vuelve a subir 2 |
| BE-ADM-03 | Repetir BE-ADM-02 | 400 "El pedido ya está cancelado" |
| BE-ADM-04 | `POST /api/security/users` con `{"userName":"vendedor1","email":"vendedor1@correo.com","password":"Vende#2026","roles":["CUSTOMER"]}` | 201 |
| BE-ADM-05 | `PATCH /api/security/users/{id del admin}/deactivate` | 400 "No puedes desactivar tu propio usuario" |
| BE-ADM-06 | `PUT /api/security/users/{id del admin}` quitando el rol `ADMIN` | 400 "No puedes quitarte el rol de administrador" |
| BE-ADM-07 | `GET /api/reports/top-selling-products` y `GET /api/reports/frequent-customers` | 200, máximo 5 registros, calculados solo con pedidos pagados |
| BE-ADM-08 | `GET /api/audit/logs?entityName=Order&page=0&size=10` | 200, solo eventos de pedidos, del más reciente al más antiguo |

## Escenario integral de punta a punta

Este escenario confirma que frontend, backend y base de datos quedan consistentes en un ciclo completo de compra. Toma unos 15 minutos y se ejecuta con dos ventanas: una normal (administrador) y una de incógnito (cliente).

1. **Admin:** en Inventario, anotar el stock actual del Balón de fútbol Golty (DEP-001). Llamarlo S.
2. **Admin:** en Promociones, confirmar que hay un periodo vigente (tarjeta verde superior).
3. **Cliente:** registrarse como cliente4@correo.com, completar Mi perfil y agregar 3 balones al carrito.
4. **Cliente:** confirmar el pedido con **Pedido aleatorio** encendido. Esperado: subtotal $ 389.700, descuentos $ 233.820, total $ 155.880.
5. **Admin:** en Inventario, el stock sigue en S (los pedidos pendientes no descuentan).
6. **Cliente:** en Mis pedidos, pagar el pedido. Esperado: estado Pagado.
7. **Admin:** el stock pasa a S − 3; en Pedidos aparece el pedido como Pagado con el mismo total.
8. **Admin:** en Reportes, el balón y el cliente aparecen en los rankings (si están entre los 5 primeros).
9. **Admin:** en Auditoría, con Entidad = Pedido, aparecen la creación y la actualización (pago) del pedido.
10. **Admin:** en Pedidos, cancelar ese pedido pagado. Esperado: el stock vuelve a S y el cliente ve el pedido como Cancelado al recargar Mis pedidos.

Si los 10 pasos coinciden, el flujo de compra funciona de extremo a extremo.

## Registro de resultados

Marcar cada grupo de casos al terminarlo. Un grupo queda **Aprobado** solo si todos sus casos coinciden con lo esperado; cualquier diferencia se anota en la tabla de defectos.

| Grupo | Casos | Resultado | Probador | Fecha | Observaciones |
|---|---|---|---|---|---|
| Autenticación (front) | FE-AUTH-01 a 09 | Pendiente | | | |
| Mi perfil (front) | FE-PER-01 a 05 | Pendiente | | | |
| Catálogo y carrito (front) | FE-CAT-01 a 09 | Pendiente | | | |
| Mis pedidos (front) | FE-PED-01 a 05 | Pendiente | | | |
| Administración (front) | FE-ADM-01 a 16 | Pendiente | | | |
| Encabezado, temas y notificaciones (front) | FE-UI-01 a 08 | Pendiente | | | |
| Seguridad (API) | BE-SEC-01 a 10 | Pendiente | | | |
| Catálogo e inventario (API) | BE-CAT-01 a 06, BE-INV-01 a 05 | Pendiente | | | |
| Promociones (API) | BE-PRO-01 a 03 | Pendiente | | | |
| Clientes y pedidos (API) | BE-PED-01 a 12 | Pendiente | | | |
| Administración (API) | BE-ADM-01 a 08 | Pendiente | | | |
| Escenario integral | Pasos 1 a 10 | Pendiente | | | |

### Defectos encontrados

| ID del caso | Resultado obtenido | Resultado esperado | Severidad (alta / media / baja) | Evidencia |
|---|---|---|---|---|
| | | | | |

Un defecto es de severidad **alta** si rompe una regla de negocio o de seguridad, **media** si afecta un flujo pero tiene alternativa, y **baja** si es visual o de texto. La evidencia es una captura de pantalla o la respuesta JSON completa de Scalar.
