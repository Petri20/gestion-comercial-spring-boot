# API de Gestión Comercial — Java y Spring Boot

API REST de gestión comercial desarrollada con Java y Spring Boot, con arquitectura en capas, validaciones, manejo centralizado de errores, **autenticación con JWT y roles** y **registro de ventas con descuento de stock transaccional**. Proyecto de portfolio personal, **en desarrollo**: hoy cubre productos, clientes, ventas, seguridad y una suite de 31 tests automatizados y documentación interactiva con Swagger, y se va a ampliar con Docker.

## 🎯 Objetivo del proyecto

Llevar al backend un dominio que ya modelé en SQL y Excel (productos, clientes, ventas y control de stock), usando el stack estándar de Java para aplicaciones empresariales: Spring Boot, Spring Data JPA, Spring Security y buenas prácticas de diseño de APIs REST.

## 🛠️ Tecnologías

- Java 21
- Spring Boot (Spring Web)
- Spring Data JPA / Hibernate
- Spring Security (autenticación JWT y autorización por roles)
- Bean Validation (Jakarta Validation)
- JUnit 5, Mockito y AssertJ (tests unitarios y de integración)
- springdoc-openapi (documentación OpenAPI 3 y Swagger UI)
- H2 (base de datos en memoria, para desarrollo)
- Maven
- Postman (pruebas manuales de los endpoints)

## 🗂️ Arquitectura

El proyecto separa responsabilidades en capas y organiza el código por módulo de negocio:

```
src/main/java/com/valentin/gestion
│
├── producto        # Entidad, repositorio, servicio, controlador y DTOs de productos
├── cliente         # Ídem para clientes (con email único)
├── venta           # Venta, DetalleVenta y registro transaccional de ventas
│
├── usuario         # Usuario, Rol (ADMIN / VENDEDOR), gestión de usuarios y admin inicial
├── auth            # Login: valida credenciales y devuelve el token
├── seguridad       # SecurityConfig, JwtService y JwtAuthenticationFilter
├── config          # OpenApiConfig: metadatos y esquema de seguridad de Swagger
│
└── error
    └── GlobalExceptionHandler.java   # Manejo centralizado de errores
```

- **Controller:** recibe el pedido HTTP y devuelve la respuesta con el código de estado correcto.
- **Service:** concentra la lógica de negocio y las transacciones.
- **Repository:** se comunica con la base de datos.
- **DTOs:** la API no expone las entidades directamente; recibe y devuelve objetos específicos.
- **Seguridad:** un filtro valida el token en cada pedido y `SecurityConfig` define qué rol accede a qué.
- **GlobalExceptionHandler:** traduce las excepciones a respuestas `400`, `401`, `404` y `409` con un formato uniforme.

## 🔐 Seguridad

### Autenticación con JWT

1. `POST /api/auth/login` recibe usuario y contraseña, y si son correctos devuelve un token firmado (HS256) con vencimiento de 60 minutos.
2. En cada pedido siguiente, el cliente envía el header `Authorization: Bearer <token>`.
3. Un filtro (`JwtAuthenticationFilter`) valida la firma y el vencimiento, y le informa a Spring Security quién es el usuario y qué rol tiene.

La API es **stateless**: el servidor no guarda sesiones, el token lleva la información necesaria.

### Roles y permisos

| Recurso                                   | ADMIN | VENDEDOR |
|--------------------------------------------|:-----:|:--------:|
| Login (`/api/auth/login`)                  | ✅ público | ✅ público |
| Documentación (Swagger UI)                 | ✅ público | ✅ público |
| Consultar productos (GET)                  | ✅    | ✅       |
| Crear, modificar o eliminar productos      | ✅    | ❌ (403) |
| Clientes (consultar, crear, modificar)     | ✅    | ✅       |
| Ventas (registrar y consultar)             | ✅    | ✅       |
| Gestión de usuarios (`/api/usuarios`)      | ✅    | ❌ (403) |

No hay registro público: solo un administrador puede crear usuarios, para que nadie pueda asignarse un rol por su cuenta.

### Buenas prácticas aplicadas

- Las contraseñas se guardan hasheadas con **BCrypt**, nunca en texto plano, y la API jamás las devuelve.
- El mensaje de error del login es genérico: no aclara si falló el usuario o la contraseña.
- El nombre de usuario está restringido (letras, números, punto, guion y guion bajo) y la contraseña exige un mínimo de 8 caracteres.
- Las claves no se versionan: `JWT_SECRET` y `ADMIN_PASSWORD` se definen por variables de entorno. Los valores por defecto de `application.properties` son solo para desarrollo local.
- El JWT está implementado a mano con las clases estándar de Java, aislado en `JwtService`, para entender cómo se firma y valida un token. En un entorno productivo se reemplazaría por una librería (jjwt o el soporte JWT de Spring Security) modificando únicamente esa clase.

## 📖 Documentación interactiva (Swagger)

Con la aplicación corriendo, la documentación completa está en **http://localhost:8080/swagger-ui.html** (la especificación OpenAPI en formato JSON, en `/v3/api-docs`). Cada endpoint incluye su descripción, ejemplos de pedido y las respuestas posibles, con sus errores (`400`, `403`, `404` y `409`).

Para probar la API directamente desde el navegador:

1. Ejecutar `POST /api/auth/login` con las credenciales del administrador y copiar el `token` de la respuesta.
2. Apretar el botón **Authorize** y pegar el token.
3. Probar cualquier endpoint: los permisos se aplican según el rol del usuario.

![Swagger UI](docs/swagger-ui.png)

Ejemplo del endpoint de ventas, con su descripción transaccional, el ejemplo de pedido y la respuesta exitosa:

![Endpoint POST /api/ventas en Swagger](docs/ventas1.png)

Y sus respuestas de error documentadas (`400`, `401`, `404` y `409`):

![Respuestas de error de POST /api/ventas](docs/ventas2.png)

## 🔌 Endpoints

### Autenticación — `/api/auth`

| Método | Endpoint           | Descripción                         | Acceso   |
|--------|---------------------|--------------------------------------|----------|
| POST   | `/api/auth/login`   | Devuelve un token JWT                | Público  |

### Usuarios — `/api/usuarios`

| Método | Endpoint           | Descripción                          | Acceso |
|--------|---------------------|---------------------------------------|--------|
| GET    | `/api/usuarios`     | Lista los usuarios                    | ADMIN  |
| POST   | `/api/usuarios`     | Crea un usuario con su rol            | ADMIN  |

### Productos — `/api/productos`

| Método | Endpoint              | Descripción                   | Acceso              |
|--------|------------------------|--------------------------------|---------------------|
| GET    | `/api/productos`       | Lista todos los productos      | ADMIN, VENDEDOR     |
| GET    | `/api/productos/{id}`  | Obtiene un producto por id     | ADMIN, VENDEDOR     |
| POST   | `/api/productos`       | Crea un producto               | ADMIN               |
| PUT    | `/api/productos/{id}`  | Modifica un producto existente | ADMIN               |
| DELETE | `/api/productos/{id}`  | Elimina un producto            | ADMIN               |

### Clientes — `/api/clientes`

| Método | Endpoint              | Descripción                   | Acceso          |
|--------|------------------------|--------------------------------|-----------------|
| GET    | `/api/clientes`        | Lista todos los clientes       | ADMIN, VENDEDOR |
| GET    | `/api/clientes/{id}`   | Obtiene un cliente por id      | ADMIN, VENDEDOR |
| POST   | `/api/clientes`        | Crea un cliente                | ADMIN, VENDEDOR |
| PUT    | `/api/clientes/{id}`   | Modifica un cliente existente  | ADMIN, VENDEDOR |

### Ventas — `/api/ventas`

| Método | Endpoint              | Descripción                                 | Acceso          |
|--------|------------------------|----------------------------------------------|-----------------|
| POST   | `/api/ventas`          | Registra una venta y descuenta el stock      | ADMIN, VENDEDOR |
| GET    | `/api/ventas`          | Lista todas las ventas                       | ADMIN, VENDEDOR |
| GET    | `/api/ventas/{id}`     | Obtiene una venta con su detalle             | ADMIN, VENDEDOR |

## 📐 Modelo de datos

| Entidad        | Campos principales                                                    |
|----------------|------------------------------------------------------------------------|
| `Producto`     | `id`, `nombre`, `precio` (> 0), `stock` (>= 0)                         |
| `Cliente`      | `id`, `nombre`, `email` (único y con formato válido)                   |
| `Venta`        | `id`, `cliente`, `fecha`, `total`, lista de `DetalleVenta`             |
| `DetalleVenta` | `producto`, `cantidad` (> 0), `precioUnitario` (precio al momento de la venta) |
| `Usuario`      | `id`, `username` (único), `password` (hash BCrypt), `rol`             |

Relaciones: un cliente tiene muchas ventas, una venta tiene muchos detalles, y cada detalle referencia un producto.

## 💼 Ejemplos de uso

### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin1234"
}
```

Respuesta `200 OK`:

```json
{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "tipo": "Bearer",
  "username": "admin",
  "rol": "ADMIN"
}
```

### Registrar una venta

```http
POST /api/ventas
Authorization: Bearer <token>
Content-Type: application/json

{
  "clienteId": 1,
  "items": [
    { "productoId": 1, "cantidad": 10 },
    { "productoId": 2, "cantidad": 2 }
  ]
}
```

Respuesta `201 Created`:

```json
{
  "id": 1,
  "fecha": "2026-12-05T11:30:00",
  "clienteId": 1,
  "cliente": "Estudio Ríos",
  "items": [
    { "productoId": 1, "producto": "Resma A4", "cantidad": 10, "precioUnitario": 4500, "subtotal": 45000 },
    { "productoId": 2, "producto": "Toner HP 85A", "cantidad": 2, "precioUnitario": 32000, "subtotal": 64000 }
  ],
  "total": 109000
}
```

### Control de stock transaccional

`VentaService.registrar` está anotado con `@Transactional`. Al registrar una venta se valida el stock de cada producto y se descuenta en la misma transacción. Si **cualquier** ítem falla (producto inexistente o stock insuficiente), se revierte todo: no queda guardada la venta ni se modifica el stock de los ítems anteriores.

Cada detalle guarda el `precioUnitario` vigente al momento de la venta, por lo que un cambio posterior de precio no altera las ventas ya registradas.

## ⚠️ Manejo de errores

| Código | Cuándo ocurre |
|:------:|----------------|
| `400`  | Datos inválidos (campos obligatorios, precio o cantidad no positivos, email o usuario mal formados) o JSON mal formado |
| `401`  | Token ausente, inválido o vencido; o credenciales incorrectas en el login |
| `403`  | El usuario está autenticado pero su rol no tiene permiso para esa acción |
| `404`  | Producto, cliente o venta inexistente |
| `409`  | Stock insuficiente, email de cliente ya registrado o nombre de usuario ya existente |

Ejemplo de stock insuficiente (`409 Conflict`):

```json
{
  "status": 409,
  "detail": "Stock insuficiente para 'Toner HP 85A': disponible 3, solicitado 99"
}
```

Ejemplo de permisos insuficientes (`403 Forbidden`):

```json
{
  "status": 403,
  "detail": "No tenés permisos para realizar esta acción"
}
```

## 🧪 Tests

Suite de **31 tests automatizados** que se corre con `./mvnw test` (en Windows, `mvnw test`):

| Tipo | Cantidad | Qué cubre |
|------|:--------:|-----------|
| Unitarios con Mockito | 12 | Lógica de `VentaService`, `ProductoService` y `ClienteService` con los repositorios simulados |
| Unitarios de seguridad | 7 | Emisión y validación de tokens JWT en `JwtService` |
| Integración de punta a punta | 11 | La aplicación completa levantada en un puerto aleatorio, probada con pedidos HTTP reales |
| Arranque del contexto | 1 | Que la aplicación inicie correctamente |

Casos destacados:

- **Venta transaccional:** una venta con dos ítems donde el segundo no tiene stock devuelve `409` y deja intacto el stock del primero (se verifica el rollback completo).
- **Seguridad del token:** se rechazan los tokens con firma alterada, vencidos, firmados con otra clave o con formato inválido. También se prueba que un vendedor no pueda cambiar su rol a `ADMIN` editando el payload del token.
- **Documentación pública:** se verifica que la especificación OpenAPI sea accesible sin token y describa los endpoints.
- **Control de acceso por rol:** sin token o con token inválido la API responde `401`; un vendedor autenticado recibe `403` al intentar crear productos o gestionar usuarios.

![Resultado de los tests](docs/tests.png)

## 🚀 Cómo correrlo

Requisitos: JDK 21. No hace falta instalar Maven: el proyecto incluye el wrapper `mvnw`.

```bash
# Linux / Mac
./mvnw spring-boot:run

# Windows
mvnw spring-boot:run
```

La API queda escuchando en `http://localhost:8080`, y la documentación interactiva en `http://localhost:8080/swagger-ui.html`.

Al iniciar se crea automáticamente un usuario administrador:

- Usuario: `admin`
- Contraseña: `admin1234` (por defecto, solo para desarrollo)

Para usar otras credenciales o una clave de firma propia, definir las variables de entorno `ADMIN_PASSWORD` y `JWT_SECRET` (mínimo 32 caracteres) antes de arrancar.

> La base H2 es en memoria: los datos y usuarios se pierden al apagar la aplicación, y el administrador se vuelve a crear en cada arranque. Está pensada para desarrollo; más adelante se reemplaza por MySQL o PostgreSQL.

## 🗺️ Próximos pasos

- [x] Productos, clientes y ventas, con descuento de stock transaccional
- [x] Autenticación con JWT y roles (administrador / vendedor)
- [x] Tests unitarios y de integración (JUnit 5 y Mockito)
- [x] Documentación con Swagger / OpenAPI
- [ ] Docker Compose con base de datos MySQL o PostgreSQL

## 📌 Sobre este proyecto

Desarrollado como práctica personal para profundizar en backend con Java y Spring Boot, en el marco de la Tecnicatura Universitaria en Programación (UTN).

**Autor:** Valentín Petri