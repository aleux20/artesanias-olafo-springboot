# Artesanías Olafo — Backend de inventario

API REST desarrollada con Spring Boot para la gestión de inventario de Artesanías Olafo. El backend administra categorías de productos, productos terminados, materias primas, proveedores y registros de entrada de materia prima.

El proyecto corresponde al programa **Tecnología en Análisis y Desarrollo de Software del SENA** y continuará evolucionando con nuevas entidades y relaciones JPA.

**Aprendiz:** Hans Alejandro Calderón Afanador  
**Ficha:** 3336223

## Objetivo general

Proporcionar servicios REST para centralizar la información comercial y operativa del inventario artesanal: datos maestros, disponibilidad de productos y materias primas, proveedores y movimientos de entrada.

La API utiliza Spring Data JPA para persistir los datos en MySQL y organiza la lógica en una arquitectura por capas basada en controladores, servicios y repositorios.

## Historial de evidencias académicas SENA

| Evidencia              | Estado informado       | Contenido conservado                                                                     |
| ---------------------- | ---------------------- | ---------------------------------------------------------------------------------------- |
| GA7-220501096-AA3-EV01 | Entregada y calificada | Construcción inicial del backend y operaciones CRUD de categorías y productos terminados |
| GA7-220501096-AA3-EV02 | Entregada y calificada | Ampliación de la documentación y del backend con materias primas y proveedores           |

Las evidencias están almacenadas fuera del código fuente. Este README describe además el estado posterior del proyecto y no debe utilizarse como prueba de entrega.

## Tecnologías utilizadas

- Java 21
- Spring Boot 4.2.0
- Spring Web MVC
- Spring Data JPA
- Jakarta Persistence/JPA
- Jakarta Validation
- MySQL 8
- Maven Wrapper (`mvnw.cmd`)
- Lombok
- Empaquetado WAR

## Arquitectura del backend

La aplicación sigue el flujo:

```text
Controller → Service → Repository → Database
```

- `Controller`: expone los recursos REST, recibe las solicitudes y valida DTO con `@Valid`.
- `Service`: aplica reglas de negocio y coordina transacciones.
- `Repository`: abstrae el acceso a datos mediante Spring Data JPA.
- `Database`: MySQL y Hibernate/JPA generan o actualizan el esquema según la configuración.

El módulo de entradas utiliza una implementación más compleja dentro de la capa de servicio: valida usuarios, proveedores y materias primas; bloquea la materia prima durante la actualización de stock; registra el movimiento y modifica el stock dentro de una transacción.

No se encontraron controladores REST para `EntradaMateriaPrima`, `MovimientoInventario` ni `Usuario`. Por lo tanto, esas clases no deben considerarse recursos HTTP disponibles.

## Estructura de directorios y paquetes

```text
src/main/java/com/olafo/artesaniasOlafoBackend
├── ArtesaniasOlafoBackendApplication.java
├── controller/
├── dto/
├── exception/
├── model/
├── repository/
└── service/

src/main/resources/
└── application.properties

src/test/java/com/olafo/artesaniasOlafoBackend/
└── ArtesaniasOlafoBackendApplicationTests.java
```

Responsabilidad de cada paquete:

| Paquete      | Responsabilidad                                                      |
| ------------ | -------------------------------------------------------------------- |
| `model`      | Entidades JPA, claves, relaciones y validaciones asociadas al modelo |
| `repository` | Interfaces `JpaRepository` y consultas personalizadas                |
| `service`    | Contratos e implementaciones de reglas de negocio                    |
| `controller` | Controladores REST y definición de rutas HTTP                        |
| `dto`        | Objetos de entrada y salida de las solicitudes REST                  |
| `exception`  | Excepciones de negocio y manejo global de errores                    |

## Modelo de datos y entidades JPA

| Entidad                | Tabla                   | Responsabilidad                                                          | Estado                             |
| ---------------------- | ----------------------- | ------------------------------------------------------------------------ | ---------------------------------- |
| `CategoriaProducto`    | `categoria_producto`    | Clasifica los productos terminados                                       | Implementada con CRUD REST         |
| `ProductoTerminado`    | `producto_terminado`    | Representa una artesanía disponible para venta                           | Implementada con CRUD REST         |
| `MateriaPrima`         | `materia_prima`         | Representa materiales, unidades y niveles de stock                       | Implementada con CRUD REST         |
| `Proveedor`            | `proveedor`             | Datos de proveedores de materias primas                                  | Implementada con CRUD REST         |
| `EntradaMateriaPrima`  | `entrada_materia_prima` | Registra una entrada de inventario de una materia prima                  | Implementada con API REST          |
| `IngresoProducto`      | `ingreso_producto`      | Registra la producción recibida como ingreso de producto terminado       | Implementada con API REST          |
| `SalidaMateriaPrima`   | `salida_materia_prima`  | Registra una salida y el descuento de una materia prima                  | Implementada con API REST          |
| `SalidaProducto`       | `salida_producto`       | Registra una venta y el descuento de un producto terminado               | Implementada con API REST          |
| `MovimientoInventario` | `movimiento_inventario` | Clase base abstracta para movimientos de inventario                      | Implementada como herencia JPA     |
| `Usuario`              | `usuario`               | Referencia mínima y de solo lectura del usuario que registra movimientos | Implementada como entidad de apoyo |

Todos los identificadores de las entidades principales usan `GenerationType.IDENTITY`, excepto `Usuario`, cuyo identificador no usa generación automática.

### Atributos y restricciones relevantes

#### `CategoriaProducto`

- Clave primaria: `id_categoria`.
- `nombre`: obligatorio, único y máximo 50 caracteres.
- `descripcion`: opcional y máximo 255 caracteres.

#### `ProductoTerminado`

- Clave primaria: `id_producto`.
- Llave foránea: `id_categoria_producto`.
- `nombre`: obligatorio y máximo 100 caracteres.
- `descripcion`: tipo `TEXT`, opcional.
- `precio_venta`: `DECIMAL(10,2)`, obligatorio y positivo en la entidad.
- `stock_actual`: entero obligatorio, no negativo.
- `activo`: obligatorio, con valor inicial `true`.
- `fecha_creacion`: fecha obligatoria, no modificable y asignada automáticamente al persistir.

#### `MateriaPrima`

- Clave primaria: `id_materia_prima`.
- `nombre`: obligatorio y máximo 100 caracteres.
- `descripcion`: tipo `TEXT`, opcional.
- `unidad_medida`: obligatoria y máximo 20 caracteres.
- `stock_actual`, `stock_minimo` y `precio_referencial`: `DECIMAL(10,2)`, obligatorios y no negativos.
- `activo`: obligatorio, con valor inicial `true`.
- `fecha_creacion`: fecha y hora asignada automáticamente al persistir.
- `stockBajoMinimo()` compara el stock actual con el mínimo y devuelve verdadero cuando es igual o menor.

#### `Proveedor`

- Clave primaria: `id_proveedor`.
- `nombre`: obligatorio y máximo 100 caracteres.
- `telefono`: máximo 20 caracteres y validación de formato mediante DTO.
- `direccion`: máximo 150 caracteres.
- `persona_contacto`: máximo 100 caracteres.

#### `MovimientoInventario`

- Clave primaria: `id_movimiento`.
- Es abstracta y usa herencia JPA `JOINED`.
- `cantidad`: `DECIMAL(10,2)`, obligatoria y mayor que cero.
- `fecha`: obligatoria.
- `observaciones`: tipo `TEXT`, opcional.
- Llave foránea: `id_usuario`.
- Discriminador: columna `tipo`.
- Subclases implementadas: `ENTRADA_MP`, `SALIDA_MP`, `INGRESO_PT` y `SALIDA_PT`.

#### `EntradaMateriaPrima`

- Hereda los campos de `MovimientoInventario`.
- Tabla propia: `entrada_materia_prima`.
- Llave primaria compartida mediante `PrimaryKeyJoinColumn(name = "id_movimiento")`.
- Llaves foráneas: `id_materia_prima` e `id_proveedor`.
- `responsable`: obligatorio y máximo 100 caracteres.

#### `IngresoProducto`

- Hereda los campos de `MovimientoInventario`.
- Tabla propia: `ingreso_producto`.
- Llave primaria compartida mediante `PrimaryKeyJoinColumn(name = "id_movimiento")`.
- Llave foránea: `id_producto`.
- `artesano_responsable`: obligatorio y máximo 100 caracteres.
- La cantidad se valida como número entero de hasta ocho dígitos.

#### `SalidaMateriaPrima`

- Hereda los campos de `MovimientoInventario`.
- Tabla propia: `salida_materia_prima`.
- Llave primaria compartida mediante `PrimaryKeyJoinColumn(name = "id_movimiento")`.
- Llave foránea: `id_materia_prima`.
- `motivo`: obligatorio y máximo 150 caracteres.
- `solicitante`: obligatorio y máximo 100 caracteres.

#### `SalidaProducto`

- Hereda los campos de `MovimientoInventario`.
- Tabla propia: `salida_producto`.
- Llave primaria compartida mediante `PrimaryKeyJoinColumn(name = "id_movimiento")`.
- Llave foránea: `id_producto`.
- `vendedor_responsable`: obligatorio y máximo 100 caracteres.
- La cantidad se valida como número entero de hasta ocho dígitos.

#### `Usuario`

- Tabla: `usuario`.
- Entidad con `@Immutable`; se utiliza como vista mínima de solo lectura para movimientos.
- Clave primaria: `id_usuario`.
- Campos: `nombre`, `username` y `activo`.
- No tiene generación automática de clave ni autenticación implementada.

## Relaciones entre entidades

| Relación                                       | Tipo JPA        | Llave foránea           | Comportamiento actual                       |
| ---------------------------------------------- | --------------- | ----------------------- | ------------------------------------------- |
| `ProductoTerminado` → `CategoriaProducto`      | `@ManyToOne`    | `id_categoria_producto` | Obligatoria y cargada de forma diferida     |
| `EntradaMateriaPrima` → `MateriaPrima`         | `@ManyToOne`    | `id_materia_prima`      | Obligatoria y cargada de forma diferida     |
| `EntradaMateriaPrima` → `Proveedor`            | `@ManyToOne`    | `id_proveedor`          | Obligatoria y cargada de forma diferida     |
| `MovimientoInventario` → `Usuario`             | `@ManyToOne`    | `id_usuario`            | Obligatoria y cargada de forma diferida     |
| `EntradaMateriaPrima` → `MovimientoInventario` | Herencia JOINED | `id_movimiento`         | Comparte la clave primaria de la clase base |
| `IngresoProducto` → `ProductoTerminado`        | `@ManyToOne`    | `id_producto`           | Obligatoria y cargada de forma diferida     |
| `IngresoProducto` → `MovimientoInventario`     | Herencia JOINED | `id_movimiento`         | Comparte la clave primaria de la clase base |
| `SalidaMateriaPrima` → `MateriaPrima`          | `@ManyToOne`    | `id_materia_prima`      | Obligatoria y cargada de forma diferida     |
| `SalidaMateriaPrima` → `MovimientoInventario`  | Herencia JOINED | `id_movimiento`         | Comparte la clave primaria de la clase base |
| `SalidaProducto` → `ProductoTerminado`         | `@ManyToOne`    | `id_producto`           | Obligatoria y cargada de forma diferida     |
| `SalidaProducto` → `MovimientoInventario`      | Herencia JOINED | `id_movimiento`         | Comparte la clave primaria de la clase base |

No se encontraron relaciones `@OneToOne` ni `@ManyToMany`, ni una colección `@OneToMany` explícita en las entidades actuales.

## Módulos funcionales

### Categorías

- Estado: implementado.
- Operaciones: listar, consultar, crear, actualizar y eliminar.
- La eliminación está protegida si existen productos asociados.
- Los nombres duplicados generan una regla de conflicto.

### Productos terminados

- Estado: implementado.
- Operaciones: listar con filtros, consultar, crear, actualizar, inactivar y reactivar.
- Permite filtrar por categoría, por nombre y por productos activos.
- La eliminación expuesta por API es lógica.

### Materias primas

- Estado: implementado.
- Operaciones: listar con filtros, consultar, crear, actualizar, inactivar y reactivar.
- Permite filtrar por nombre, estado activo y nivel de stock menor o igual al mínimo.
- La eliminación expuesta por API es lógica.

### Proveedores

- Estado: implementado.
- Operaciones: listar con filtro por nombre, consultar, crear, actualizar y eliminar.

### Entradas de materia prima

- Estado: implementado.
- Operaciones: listar con filtros, consultar y registrar entradas.
- El servicio valida usuario, proveedor y materia prima activa.
- La cantidad registrada suma al stock de la materia prima dentro de una transacción.
- Los movimientos son históricos y no admiten edición ni eliminación por API.

### Ingresos de producto terminado

- Estado: implementado.
- Operaciones: listar con filtros, consultar y registrar ingresos.
- El servicio valida usuario y producto activo.
- La cantidad se registra en unidades enteras y suma al stock del producto dentro de una transacción.
- Los movimientos son históricos y no admiten edición ni eliminación por API.

### Salidas de materia prima

- Estado: implementado.
- Operaciones: listar con filtros, consultar y registrar salidas.
- El servicio valida usuario y materia prima activa.
- La cantidad debe estar disponible; una salida resta stock y no puede dejarlo negativo.
- Los movimientos son históricos y no admiten edición ni eliminación por API.

### Salidas de producto terminado

- Estado: implementado.
- Operaciones: listar con filtros, consultar y registrar salidas por venta.
- El servicio valida usuario y producto activo.
- La cantidad se registra en unidades enteras y no puede superar el stock disponible.
- La respuesta calcula el valor total como cantidad por el precio de venta vigente.
- Los movimientos son históricos y no admiten edición ni eliminación por API.

### Usuarios

- Estado: entidad de apoyo en desarrollo.
- Existe un repositorio de consulta y validación de usuarios activos.
- No existe CRUD REST ni módulo de autenticación.

## Endpoints REST implementados

La URL base predeterminada es `http://localhost:8080`.

### Categorías

| Método   | Ruta                   | Descripción                                   | Parámetros      | Entrada                    | Respuesta                   |
| -------- | ---------------------- | --------------------------------------------- | --------------- | -------------------------- | --------------------------- |
| `GET`    | `/api/categorias`      | Lista todas las categorías                    | Ninguno         | —                          | `200` con lista             |
| `GET`    | `/api/categorias/{id}` | Consulta una categoría                        | `id` en la ruta | —                          | `200` o `404`               |
| `POST`   | `/api/categorias`      | Crea una categoría                            | Ninguno         | `CategoriaProductoRequest` | `201` o `400/409`           |
| `PUT`    | `/api/categorias/{id}` | Actualiza una categoría                       | `id` en la ruta | `CategoriaProductoRequest` | `200`, `400`, `404` o `409` |
| `DELETE` | `/api/categorias/{id}` | Elimina una categoría sin productos asociados | `id` en la ruta | —                          | `204`, `404` o `409`        |

Ejemplo de entrada:

```json
{
  "nombre": "Cerámica",
  "descripcion": "Artesanías elaboradas en cerámica"
}
```

### Productos terminados

| Método   | Ruta                          | Descripción             | Parámetros                                        | Entrada                    | Respuesta            |
| -------- | ----------------------------- | ----------------------- | ------------------------------------------------- | -------------------------- | -------------------- |
| `GET`    | `/api/productos`              | Lista productos         | `idCategoria`, `nombre`, `soloActivos` opcionales | —                          | `200`                |
| `GET`    | `/api/productos/{id}`         | Consulta un producto    | `id` en la ruta                                   | —                          | `200` o `404`        |
| `POST`   | `/api/productos`              | Crea un producto activo | Ninguno                                           | `ProductoTerminadoRequest` | `201`, `400` o `404` |
| `PUT`    | `/api/productos/{id}`         | Actualiza un producto   | `id` en la ruta                                   | `ProductoTerminadoRequest` | `200`, `400` o `404` |
| `DELETE` | `/api/productos/{id}`         | Inactiva el producto    | `id` en la ruta                                   | —                          | `204` o `404`        |
| `PATCH`  | `/api/productos/{id}/activar` | Reactiva el producto    | `id` en la ruta                                   | —                          | `200` o `404`        |

Ejemplo de entrada:

```json
{
  "idCategoria": 1,
  "nombre": "Taza esmaltada",
  "descripcion": "Taza artesanal de cerámica",
  "precioVenta": 18000.0,
  "stockActual": 20
}
```

### Materias primas

| Método   | Ruta                                | Descripción                 | Parámetros                                       | Entrada               | Respuesta                   |
| -------- | ----------------------------------- | --------------------------- | ------------------------------------------------ | --------------------- | --------------------------- |
| `GET`    | `/api/materias-primas`              | Lista materias primas       | `nombre`, `soloActivas`, `bajoMinimo` opcionales | —                     | `200`                       |
| `GET`    | `/api/materias-primas/{id}`         | Consulta una materia prima  | `id` en la ruta                                  | —                     | `200` o `404`               |
| `POST`   | `/api/materias-primas`              | Crea una materia activa     | Ninguno                                          | `MateriaPrimaRequest` | `201`, `400` o `409`        |
| `PUT`    | `/api/materias-primas/{id}`         | Actualiza una materia prima | `id` en la ruta                                  | `MateriaPrimaRequest` | `200`, `400`, `404` o `409` |
| `DELETE` | `/api/materias-primas/{id}`         | Inactiva la materia prima   | `id` en la ruta                                  | —                     | `204` o `404`               |
| `PATCH`  | `/api/materias-primas/{id}/activar` | Reactiva la materia prima   | `id` en la ruta                                  | —                     | `200` o `404`               |

Ejemplo de entrada:

```json
{
  "nombre": "Lana natural",
  "descripcion": "Lana de oveja para tejido",
  "unidadMedida": "kg",
  "stockActual": 12.5,
  "stockMinimo": 5.0,
  "precioReferencial": 32000.0
}
```

Filtros disponibles:

```text
/api/materias-primas?nombre=lana&soloActivas=true&bajoMinimo=true
```

### Proveedores

| Método   | Ruta                    | Descripción            | Parámetros        | Entrada            | Respuesta                   |
| -------- | ----------------------- | ---------------------- | ----------------- | ------------------ | --------------------------- |
| `GET`    | `/api/proveedores`      | Lista proveedores      | `nombre` opcional | —                  | `200`                       |
| `GET`    | `/api/proveedores/{id}` | Consulta un proveedor  | `id` en la ruta   | —                  | `200` o `404`               |
| `POST`   | `/api/proveedores`      | Crea un proveedor      | Ninguno           | `ProveedorRequest` | `201`, `400` o `409`        |
| `PUT`    | `/api/proveedores/{id}` | Actualiza un proveedor | `id` en la ruta   | `ProveedorRequest` | `200`, `400`, `404` o `409` |
| `DELETE` | `/api/proveedores/{id}` | Elimina un proveedor   | `id` en la ruta   | —                  | `204`, `404` o `409`        |

Ejemplo de entrada:

```json
{
  "nombre": "Fibras del Norte",
  "telefono": "+57 300 123 4567",
  "direccion": "Calle 10 # 20-30",
  "personaContacto": "María López"
}
```

### Entradas de materia prima

| Método | Ruta                               | Descripción                       | Parámetros                                                   | Entrada                      | Respuesta                   |
| ------ | ---------------------------------- | --------------------------------- | ------------------------------------------------------------ | ---------------------------- | --------------------------- |
| `GET`  | `/api/entradas-materia-prima`      | Lista entradas                    | `idMateriaPrima`, `idProveedor`, `desde`, `hasta` opcionales | —                            | `200`                       |
| `GET`  | `/api/entradas-materia-prima/{id}` | Consulta una entrada              | `id` en la ruta                                              | —                            | `200` o `404`               |
| `POST` | `/api/entradas-materia-prima`      | Registra una entrada y suma stock | Ninguno                                                      | `EntradaMateriaPrimaRequest` | `201`, `400`, `404` o `409` |

```json
{
  "idMateriaPrima": 1,
  "idProveedor": 1,
  "cantidad": 10.5,
  "fecha": "2026-12-08",
  "responsable": "Ana Gómez",
  "observaciones": "Compra mensual",
  "idUsuario": 1
}
```

### Ingresos de producto terminado

| Método | Ruta                          | Descripción                      | Parámetros                                | Entrada                  | Respuesta                   |
| ------ | ----------------------------- | -------------------------------- | ----------------------------------------- | ------------------------ | --------------------------- |
| `GET`  | `/api/ingresos-producto`      | Lista ingresos                   | `idProducto`, `desde`, `hasta` opcionales | —                        | `200`                       |
| `GET`  | `/api/ingresos-producto/{id}` | Consulta un ingreso              | `id` en la ruta                           | —                        | `200` o `404`               |
| `POST` | `/api/ingresos-producto`      | Registra un ingreso y suma stock | Ninguno                                   | `IngresoProductoRequest` | `201`, `400`, `404` o `409` |

```json
{
  "idProducto": 1,
  "cantidad": 5,
  "fecha": "2026-12-08",
  "artesanoResponsable": "Carlos Ruiz",
  "observaciones": "Producción terminada",
  "idUsuario": 1
}
```

### Salidas de materia prima

| Método | Ruta                              | Descripción                       | Parámetros                                    | Entrada                     | Respuesta                   |
| ------ | --------------------------------- | --------------------------------- | --------------------------------------------- | --------------------------- | --------------------------- |
| `GET`  | `/api/salidas-materia-prima`      | Lista salidas                     | `idMateriaPrima`, `desde`, `hasta` opcionales | —                           | `200`                       |
| `GET`  | `/api/salidas-materia-prima/{id}` | Consulta una salida               | `id` en la ruta                               | —                           | `200` o `404`               |
| `POST` | `/api/salidas-materia-prima`      | Registra una salida y resta stock | Ninguno                                       | `SalidaMateriaPrimaRequest` | `201`, `400`, `404` o `409` |

```json
{
  "idMateriaPrima": 1,
  "cantidad": 2.25,
  "fecha": "2026-12-08",
  "motivo": "Producción de pedidos",
  "solicitante": "Carlos Ruiz",
  "observaciones": "Pedido número 25",
  "idUsuario": 1
}
```

### Salidas de producto terminado

| Método | Ruta                         | Descripción                                 | Parámetros                                | Entrada                 | Respuesta                   |
| ------ | ---------------------------- | ------------------------------------------- | ----------------------------------------- | ----------------------- | --------------------------- |
| `GET`  | `/api/salidas-producto`      | Lista salidas                               | `idProducto`, `desde`, `hasta` opcionales | —                       | `200`                       |
| `GET`  | `/api/salidas-producto/{id}` | Consulta una salida                         | `id` en la ruta                           | —                       | `200` o `404`               |
| `POST` | `/api/salidas-producto`      | Registra una salida por venta y resta stock | Ninguno                                   | `SalidaProductoRequest` | `201`, `400`, `404` o `409` |

```json
{
  "idProducto": 1,
  "cantidad": 2,
  "fecha": "2026-12-08",
  "vendedorResponsable": "María López",
  "observaciones": "Venta mostrada",
  "idUsuario": 1
}
```

Los filtros de fechas de todos los movimientos aceptan formato ISO `AAAA-MM-DD`. Si se envían `desde` y `hasta`, `desde` no puede ser posterior a `hasta`.

## DTO y validaciones

Las solicitudes POST y PUT utilizan records de Java ubicados en `dto`. Se aplican validaciones con `@Valid`, Bean Validation y anotaciones de Jakarta.

| DTO                           | Uso                                                       |
| ----------------------------- | --------------------------------------------------------- |
| `CategoriaProductoRequest`    | Crear o actualizar una categoría                          |
| `CategoriaProductoResponse`   | Respuesta de categorías                                   |
| `ProductoTerminadoRequest`    | Crear o actualizar un producto                            |
| `ProductoTerminadoResponse`   | Respuesta de productos con categoría                      |
| `MateriaPrimaRequest`         | Crear o actualizar una materia prima                      |
| `MateriaPrimaResponse`        | Respuesta de materias primas e indicación de stock mínimo |
| `ProveedorRequest`            | Crear o actualizar un proveedor                           |
| `ProveedorResponse`           | Respuesta de proveedores                                  |
| `EntradaMateriaPrimaRequest`  | Registrar una entrada de materia prima por REST           |
| `EntradaMateriaPrimaResponse` | Consultar una entrada con el stock actualizado            |
| `IngresoProductoRequest`      | Registrar un ingreso de producto terminado                |
| `IngresoProductoResponse`     | Consultar un ingreso con el stock actual del producto     |
| `SalidaMateriaPrimaRequest`   | Registrar una salida de materia prima                     |
| `SalidaMateriaPrimaResponse`  | Consultar una salida con stock actual y alerta mínima     |
| `SalidaProductoRequest`       | Registrar una salida de producto terminado                |
| `SalidaProductoResponse`      | Consultar una salida con stock actual y valor total       |

Las validaciones principales incluyen campos obligatorios, límites de longitud, valores numéricos no negativos o positivos, máximo de enteros y decimales, formato del teléfono y fechas no futuras para entradas.

## Manejo global de excepciones

`GlobalExceptionHandler` utiliza `@RestControllerAdvice` y devuelve respuestas `ProblemDetail`.

| Excepción o condición                 | Código HTTP | Resultado                                     |
| ------------------------------------- | ----------- | --------------------------------------------- |
| `RecursoNoEncontradoException`        | `404`       | Recurso inexistente                           |
| `ReglaNegocioException`               | `409`       | Regla de negocio incumplida                   |
| `MethodArgumentNotValidException`     | `400`       | Validación fallida; incluye el mapa `errores` |
| `HttpMessageNotReadableException`     | `400`       | JSON inválido o cuerpo no legible             |
| `MethodArgumentTypeMismatchException` | `400`       | Parámetro con tipo inválido                   |
| `DataIntegrityViolationException`     | `409`       | Restricción de base de datos                  |

Las eliminaciones e inactivaciones exitosas responden `204 No Content`.

## Configuración del entorno

Requisitos:

- JDK 21
- MySQL 8
- Maven o el Maven Wrapper incluido
- Postman para pruebas manuales

Crear la base de datos:

```sql
CREATE DATABASE artesanias_olafo;
```

Configurar `src/main/resources/application.properties`:

```properties
spring.application.name=artesaniasOlafoBackend
server.port=8080

spring.datasource.url=jdbc:mysql://localhost:3306/artesanias_olafo
spring.datasource.username=root
spring.datasource.password=tu_clave
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

No publicar credenciales reales en el repositorio.

## Instalación y ejecución

Desde PowerShell, en la carpeta del proyecto:

```powershell
.\mvnw.cmd spring-boot:run
```

Ejecutar las pruebas:

```powershell
.\mvnw.cmd test
```

Empaquetar el proyecto:

```powershell
.\mvnw.cmd package
```

La API estará disponible en `http://localhost:8080`.

## Pruebas de la API con Postman

En Postman, configurar las variables:

| Variable      | Valor inicial                          |
| ------------- | -------------------------------------- |
| `baseUrl`     | `http://localhost:8080`                |
| `categoriaId` | Vacía; guardar el `idCategoria` creado |
| `productoId`  | Vacía; guardar el `idProducto` creado  |
| `materialId`  | Vacía; guardar el `idMaterial` creado  |
| `proveedorId` | Vacía; guardar el `idProveedor` creado |
| `usuarioId`   | ID de un usuario activo existente      |

Flujo de comprobación:

1. Crear una categoría con `POST {{baseUrl}}/api/categorias`.
2. Consultar categorías con `GET {{baseUrl}}/api/categorias`.
3. Crear un producto asociado a la categoría con `POST {{baseUrl}}/api/productos`.
4. Consultar el producto y aplicar el filtro `?idCategoria={{categoriaId}}&soloActivos=true`.
5. Inactivar el producto con `DELETE {{baseUrl}}/api/productos/{{productoId}}`.
6. Reactivar el producto con `PATCH {{baseUrl}}/api/productos/{{productoId}}/activar`.
7. Intentar eliminar la categoría asociada al producto y verificar `409`.
8. Crear una materia prima con `POST {{baseUrl}}/api/materias-primas`.
9. Consultar materiales bajo el mínimo con `GET {{baseUrl}}/api/materias-primas?soloActivas=true&bajoMinimo=true`.
10. Crear, consultar y actualizar un proveedor.
11. Registrar una entrada de materia prima con `POST {{baseUrl}}/api/entradas-materia-prima`, usando `idUsuario={{usuarioId}}`.
12. Registrar un ingreso de producto con `POST {{baseUrl}}/api/ingresos-producto`, usando `idUsuario={{usuarioId}}`.
13. Registrar una salida de materia prima y comprobar el descuento de stock.
14. Registrar una salida de producto y comprobar el descuento de stock y el valor total informado.

Consultar las tablas en MySQL Workbench permite verificar la persistencia de categorías, productos, materias primas, proveedores y movimientos de inventario.

Para probar los movimientos, configurar además `usuarioId` con un usuario activo existente. Los módulos permiten registrar y consultar entradas de materia prima, ingresos de producto, salidas de materia prima y salidas de producto mediante las rutas documentadas.

## Estado actual del desarrollo

| Estado                    | Componentes                                                                                |
| ------------------------- | ------------------------------------------------------------------------------------------ |
| Implementado              | Categorías, productos terminados, materias primas y proveedores con controladores REST     |
| Implementado              | Entradas y salidas de materia prima, ingresos y salidas de producto con controladores REST |
| Implementado internamente | Modelo JOINED de movimientos de inventario y entidad de usuario de apoyo                   |
| Pendiente de verificación | Prueba integral automatizada de movimientos y autenticación de usuarios                    |

El código contiene un contexto de prueba Spring Boot básico. No se encontró una suite amplia de pruebas unitarias o de integración para todos los endpoints.

## Funcionalidades pendientes o próximas etapas

- Completar el módulo de usuarios y autenticación antes de confiar en `idUsuario` dentro de las solicitudes.
- Incorporar pruebas automatizadas para controladores, servicios y repositorios.
- Documentar nuevos movimientos de inventario si se implementan como subclases de `MovimientoInventario`.
