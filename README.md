# API de Gestión Comercial — Java y Spring Boot

API REST de gestión comercial desarrollada con Java y Spring Boot, con arquitectura en capas, validaciones y manejo centralizado de errores. Proyecto de portfolio personal, **en desarrollo**: por ahora incluye la gestión de productos y se va a ampliar con clientes, ventas y autenticación.

## 🎯 Objetivo del proyecto

Llevar al backend un dominio que ya modelé en SQL y Excel (productos, clientes, ventas y control de stock), usando el stack estándar de Java para aplicaciones empresariales: Spring Boot, Spring Data JPA y buenas prácticas de diseño de APIs REST.

## 🛠️ Tecnologías

- Java
- Spring Boot (Spring Web)
- Spring Data JPA / Hibernate
- Bean Validation (Jakarta Validation)
- H2 (base de datos en memoria, para desarrollo)
- Maven
- Postman (pruebas manuales de los endpoints)

## 🗂️ Arquitectura

El proyecto separa responsabilidades en capas:

```
src/main/java/com/valentin/gestion
│
├── producto
│   ├── Producto.java                       # Entidad JPA
│   ├── ProductoRepository.java             # Acceso a datos (Spring Data JPA)
│   ├── ProductoService.java                # Lógica de negocio y transacciones
│   ├── ProductoController.java             # Endpoints REST
│   ├── ProductoRequest.java                # DTO de entrada, con validaciones
│   ├── ProductoResponse.java               # DTO de salida
│   └── ProductoNoEncontradoException.java  # Excepción de dominio
│
└── error
    └── GlobalExceptionHandler.java         # Manejo centralizado de errores
```

- **Controller:** recibe el pedido HTTP y devuelve la respuesta con el código de estado correcto.
- **Service:** concentra la lógica y las transacciones.
- **Repository:** se comunica con la base de datos.
- **DTOs:** la API no expone la entidad directamente; recibe y devuelve objetos específicos.
- **GlobalExceptionHandler:** traduce las excepciones a respuestas `404` y `400` con un formato uniforme.

## 🔌 Endpoints

Ruta base: `/api/productos`

| Método | Endpoint              | Descripción                   | Respuesta exitosa |
|--------|------------------------|--------------------------------|:-----------------:|
| GET    | `/api/productos`       | Lista todos los productos      | 200               |
| GET    | `/api/productos/{id}`  | Obtiene un producto por id     | 200               |
| POST   | `/api/productos`       | Crea un producto               | 201               |
| PUT    | `/api/productos/{id}`  | Modifica un producto existente | 200               |
| DELETE | `/api/productos/{id}`  | Elimina un producto            | 204               |

### Modelo de datos

| Campo    | Tipo    | Reglas                       |
|----------|---------|-------------------------------|
| `id`     | Long    | Generado automáticamente      |
| `nombre` | String  | Obligatorio, no puede ser vacío |
| `precio` | Decimal | Obligatorio, mayor a 0        |
| `stock`  | Integer | Obligatorio, mayor o igual a 0 |

### Ejemplo: crear un producto

```http
POST /api/productos
Content-Type: application/json

{
  "nombre": "Resma A4",
  "precio": 4500,
  "stock": 120
}
```

Respuesta `201 Created`:

```json
{
  "id": 1,
  "nombre": "Resma A4",
  "precio": 4500,
  "stock": 120
}
```

### Manejo de errores

Producto inexistente (`GET /api/productos/99`) → `404 Not Found`:

```json
{
  "status": 404,
  "detail": "No existe un producto con id 99"
}
```

Datos inválidos (precio negativo, nombre vacío, etc.) → `400 Bad Request`, con el detalle de cada campo:

```json
{
  "status": 400,
  "detail": "Datos inválidos",
  "errores": {
    "precio": "El precio debe ser mayor a 0"
  }
}
```

## 🚀 Cómo correrlo

Requisitos: JDK instalado (versión 21 o superior). No hace falta instalar Maven: el proyecto incluye el wrapper `mvnw`.

```bash
# Linux / Mac
./mvnw spring-boot:run

# Windows
mvnw spring-boot:run
```

La API queda escuchando en `http://localhost:8080`.

> La base H2 es en memoria: los datos se pierden al apagar la aplicación. Está pensada para desarrollo; más adelante se reemplaza por MySQL o PostgreSQL.

## 🗺️ Próximos pasos

- [ ] Clientes y ventas, con descuento de stock transaccional
- [ ] Autenticación con JWT y roles (administrador / vendedor)
- [ ] Tests unitarios y de integración (JUnit y Mockito)
- [ ] Documentación con Swagger / OpenAPI
- [ ] Docker Compose con base de datos MySQL o PostgreSQL

## 📌 Sobre este proyecto

Desarrollado como práctica personal para profundizar en backend con Java y Spring Boot, en el marco de la Tecnicatura Universitaria en Programación (UTN).

**Autor:** Valentín Petri
