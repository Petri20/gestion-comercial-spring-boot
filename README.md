# API de Gestión Comercial — Java y Spring Boot

API REST de gestión comercial desarrollada con Java y Spring Boot, con arquitectura en capas, validaciones, manejo centralizado de errores y **registro de ventas con descuento de stock transaccional**. Proyecto de portfolio personal, **en desarrollo**: hoy cubre productos, clientes y ventas, y se va a ampliar con autenticación y tests.

## 🎯 Objetivo del proyecto

Llevar al backend un dominio que ya modelé en SQL y Excel (productos, clientes, ventas y control de stock), usando el stack estándar de Java para aplicaciones empresariales: Spring Boot, Spring Data JPA y buenas prácticas de diseño de APIs REST.

## 🛠️ Tecnologías

- Java 21
- Spring Boot (Spring Web)
- Spring Data JPA / Hibernate
- Bean Validation (Jakarta Validation)
- H2 (base de datos en memoria, para desarrollo)
- Maven
- Postman (pruebas manuales de los endpoints)

## 🗂️ Arquitectura

El proyecto separa responsabilidades en capas y organiza el código por módulo de negocio:

```
src/main/java/com/valentin/gestion
│
├── producto
│   ├── Producto.java                       # Entidad JPA
│   ├── ProductoRepository.java
│   ├── ProductoService.java
│   ├── ProductoController.java
│   ├── ProductoRequest.java / ProductoResponse.java   # DTOs
│   └── ProductoNoEncontradoException.java
│
├── cliente
│   ├── Cliente.java
│   ├── ClienteRepository.java
│   ├── ClienteService.java
│   ├── ClienteController.java
│   ├── ClienteRequest.java / ClienteResponse.java
│   ├── ClienteNoEncontradoException.java
│   └── EmailYaRegistradoException.java
│
├── venta
│   ├── Venta.java                          # Cabecera de la venta
│   ├── DetalleVenta.java                   # Línea de venta (producto, cantidad, precio)
│   ├── VentaRepository.java
│   ├── VentaService.java                   # Registro transaccional de ventas
│   ├── VentaController.java
│   ├── VentaRequest.java / ItemVentaRequest.java
│   ├── VentaResponse.java / ItemVentaResponse.java
│   ├── VentaNoEncontradaException.java
│   └── StockInsuficienteException.java
│
└── error
    └── GlobalExceptionHandler.java         # Manejo centralizado de errores
```

- **Controller:** recibe el pedido HTTP y devuelve la respuesta con el código de estado correcto.
- **Service:** concentra la lógica de negocio y las transacciones.
- **Repository:** se comunica con la base de datos.
- **DTOs:** la API no expone las entidades directamente; recibe y devuelve objetos específicos.
- **GlobalExceptionHandler:** traduce las excepciones a respuestas `400`, `404` y `409` con un formato uniforme.

## 🔌 Endpoints

### Productos — `/api/productos`

| Método | Endpoint              | Descripción                   | Respuesta exitosa |
|--------|------------------------|--------------------------------|:-----------------:|
| GET    | `/api/productos`       | Lista todos los productos      | 200               |
| GET    | `/api/productos/{id}`  | Obtiene un producto por id     | 200               |
| POST   | `/api/productos`       | Crea un producto               | 201               |
| PUT    | `/api/productos/{id}`  | Modifica un producto existente | 200               |
| DELETE | `/api/productos/{id}`  | Elimina un producto            | 204               |

### Clientes — `/api/clientes`

| Método | Endpoint              | Descripción                   | Respuesta exitosa |
|--------|------------------------|--------------------------------|:-----------------:|
| GET    | `/api/clientes`        | Lista todos los clientes       | 200               |
| GET    | `/api/clientes/{id}`   | Obtiene un cliente por id      | 200               |
| POST   | `/api/clientes`        | Crea un cliente                | 201               |
| PUT    | `/api/clientes/{id}`   | Modifica un cliente existente  | 200               |

### Ventas — `/api/ventas`

| Método | Endpoint              | Descripción                                       | Respuesta exitosa |
|--------|------------------------|----------------------------------------------------|:-----------------:|
| POST   | `/api/ventas`          | Registra una venta y descuenta el stock            | 201               |
| GET    | `/api/ventas`          | Lista todas las ventas                             | 200               |
| GET    | `/api/ventas/{id}`     | Obtiene una venta con su detalle                   | 200               |

## 📐 Modelo de datos

| Entidad        | Campos principales                                                    |
|----------------|------------------------------------------------------------------------|
| `Producto`     | `id`, `nombre`, `precio` (> 0), `stock` (>= 0)                         |
| `Cliente`      | `id`, `nombre`, `email` (único y con formato válido)                   |
| `Venta`        | `id`, `cliente`, `fecha`, `total`, lista de `DetalleVenta`             |
| `DetalleVenta` | `producto`, `cantidad` (> 0), `precioUnitario` (precio al momento de la venta) |

Relaciones: un cliente tiene muchas ventas, una venta tiene muchos detalles, y cada detalle referencia un producto.

## 💼 Ejemplo: registrar una venta

```http
POST /api/ventas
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
| `400`  | Datos inválidos (campos obligatorios, precio o cantidad no positivos, email mal formado) o JSON mal formado |
| `404`  | Producto, cliente o venta inexistente |
| `409`  | Stock insuficiente o email de cliente ya registrado |

Ejemplo de stock insuficiente (`409 Conflict`):

```json
{
  "status": 409,
  "detail": "Stock insuficiente para 'Toner HP 85A': disponible 3, solicitado 99"
}
```

Ejemplo de datos inválidos (`400 Bad Request`):

```json
{
  "status": 400,
  "detail": "Datos inválidos",
  "errores": {
    "items[0].cantidad": "La cantidad debe ser mayor a 0"
  }
}
```

## 🚀 Cómo correrlo

Requisitos: JDK 21. No hace falta instalar Maven: el proyecto incluye el wrapper `mvnw`.

```bash
# Linux / Mac
./mvnw spring-boot:run

# Windows
mvnw spring-boot:run
```

La API queda escuchando en `http://localhost:8080`.

> La base H2 es en memoria: los datos se pierden al apagar la aplicación. Está pensada para desarrollo; más adelante se reemplaza por MySQL o PostgreSQL.

## 🗺️ Próximos pasos

- [x] Productos, clientes y ventas, con descuento de stock transaccional
- [ ] Autenticación con JWT y roles (administrador / vendedor)
- [ ] Tests unitarios y de integración (JUnit y Mockito)
- [ ] Documentación con Swagger / OpenAPI
- [ ] Docker Compose con base de datos MySQL o PostgreSQL

## 📌 Sobre este proyecto

Desarrollado como práctica personal para profundizar en backend con Java y Spring Boot, en el marco de la Tecnicatura Universitaria en Programación (UTN).

**Autor:** Valentín Petri