# TechLab - API REST E-commerce

API REST desarrollada con Java y Spring Boot para gestionar un sistema de comercio electrónico. Permite administrar productos, categorías, usuarios, carritos de compra y pedidos, con persistencia de datos en MySQL.

## Tecnologías utilizadas

- Java 17
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL 8
- Maven

## Funcionalidades

- **Gestión de productos:** crear, consultar, modificar y eliminar productos.
- **Gestión de categorías:** crear, consultar, modificar y eliminar categorías.
- **Gestión de usuarios:** registrar, consultar, modificar y eliminar usuarios.
- **Carrito de compras:** agregar productos, modificar cantidades, eliminar productos y consultar el total.
- **Gestión de pedidos:** crear pedidos a partir del carrito y consultar su información.
- **Historial de compras:** consultar los pedidos asociados a un usuario.
- **Control de stock:** validar la disponibilidad de productos y descontar unidades al confirmar una compra. Si un pedido confirmado se cancela, las unidades se devuelven al stock.
- **Alertas de stock mínimo:** consultar los productos cuyo stock se encuentra por debajo del límite establecido.
- **Estados de pedidos:** PENDIENTE, CONFIRMADO, ENVIADO, ENTREGADO y CANCELADO.
- **Validaciones:** validación de datos y manejo centralizado de excepciones mediante respuestas HTTP.

## Requisitos previos

Para ejecutar el proyecto se necesita tener instalado:

- JDK 17.
- MySQL Server 8.
- MySQL Workbench (opcional, para administrar la base de datos).

## Configuración de la base de datos

1. Iniciar el servidor MySQL.
2. Crear una base de datos llamada `techlab`:

```sql
CREATE DATABASE techlab;
```

3. En la carpeta raíz del proyecto, crear un archivo llamado `.env`.
4. Copiar el contenido de `.env.example` y configurar la contraseña del usuario MySQL:

```env
DB_PASSWORD=tu_contraseña_mysql
```

**Importante:** el archivo `.env` contiene información sensible y no debe subirse al repositorio. El proyecto incluye `.env.example` como referencia para configurar la conexión.

### Respaldo de la base de datos

El proyecto incluye el archivo `techlab.sql`, que contiene la estructura de las tablas de la base de datos.

Los datos iniciales de categorías, productos y usuarios se cargan automáticamente mediante `data.sql` al iniciar la aplicación.

Por lo tanto, no es necesario importar `techlab.sql` para ejecutar el proyecto, ya que Hibernate crea o actualiza las tablas automáticamente.

## Ejecución del proyecto

Desde una terminal ubicada en la carpeta raíz del proyecto, ejecutar:

```bash
.\mvnw.cmd spring-boot:run
```

La API estará disponible en:

[http://localhost:8080](http://localhost:8080)

Al iniciar, Hibernate crea o actualiza las tablas y `data.sql` carga los datos iniciales configurados.

## Endpoints

### Productos

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/productos` | Listar productos |
| GET | `/api/productos/{id}` | Consultar producto por ID |
| GET | `/api/productos/buscar?nombre=teclado` | Buscar productos por nombre |
| GET | `/api/productos/stock-bajo?minimo=5` | Consultar productos con stock bajo |
| POST | `/api/productos` | Crear producto |
| PUT | `/api/productos/{id}` | Modificar producto |
| DELETE | `/api/productos/{id}` | Eliminar producto |

### Categorías

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/categorias` | Listar categorías |
| GET | `/api/categorias/{id}` | Consultar categoría |
| POST | `/api/categorias` | Crear categoría |
| PUT | `/api/categorias/{id}` | Modificar categoría |
| DELETE | `/api/categorias/{id}` | Eliminar categoría |

### Usuarios

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/usuarios` | Listar usuarios |
| GET | `/api/usuarios/{id}` | Consultar usuario |
| POST | `/api/usuarios` | Crear usuario |
| PUT | `/api/usuarios/{id}` | Modificar usuario |
| DELETE | `/api/usuarios/{id}` | Eliminar usuario |
| GET | `/api/usuarios/{id}/pedidos` | Consultar historial de pedidos del usuario |

### Carrito

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/carrito` | Consultar carrito |
| GET | `/api/carrito/total` | Consultar total |
| POST | `/api/carrito` | Agregar producto |
| PUT | `/api/carrito/{itemId}` | Modificar cantidad |
| DELETE | `/api/carrito/{itemId}` | Eliminar producto |
| DELETE | `/api/carrito` | Vaciar carrito |

### Pedidos

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/pedidos` | Listar pedidos |
| GET | `/api/pedidos/{id}` | Consultar pedido |
| GET | `/api/pedidos/cliente/{cliente}` | Consultar pedidos por cliente |
| POST | `/api/pedidos` | Crear pedido a partir del carrito |
| PUT | `/api/pedidos/{id}/estado` | Actualizar estado del pedido |

## Pruebas de la API

El proyecto incluye archivos `.http` dentro de la carpeta `requests`, que permiten probar los endpoints desde Visual Studio Code utilizando la extensión **REST Client**.

Archivos incluidos:

- `productos.http`
- `categorias.http`
- `usuarios.http`
- `carrito.http`
- `pedidos.http`
- `flujo-compra.http`

## Manejo de errores

La API utiliza excepciones personalizadas y un manejador centralizado para responder ante errores, como recursos inexistentes, solicitudes inválidas y datos que no cumplen las validaciones.

Principales códigos de respuesta HTTP:

- **200 OK:** operación realizada correctamente.
- **201 Created:** recurso creado correctamente.
- **204 No Content:** operación realizada sin contenido de respuesta.
- **400 Bad Request:** solicitud inválida o datos incorrectos.
- **404 Not Found:** recurso inexistente.

## Estructura del proyecto

```text
src/main/java/com/techlab/
├── controller/
├── exception/
├── model/
├── repository/
└── service/

src/main/resources/
├── application.properties
└── data.sql

requests/
├── productos.http
├── categorias.http
├── usuarios.http
├── carrito.http
├── pedidos.http
└── flujo-compra.http

.env.example
.gitignore
techlab.sql
pom.xml
README.md
```