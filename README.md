# Tienda de Ropa – Backend (Spring Boot + MySQL)

API REST de la tienda online (DSY1104 Desarrollo Fullstack II, Evaluación Parcial 3).

## Requisitos
- Java 17 o superior y Maven 3.9+
- MySQL 8 (o Docker)

## Cómo ejecutarlo
1. Base de datos (opción Docker):
   ```bash
   docker compose up -d
   ```
   Sin Docker: instala MySQL con usuario `root` / clave `root`. Las tablas se crean solas.
2. Backend:
   ```bash
   mvn spring-boot:run
   ```
3. Swagger: http://localhost:8080/swagger-ui.html

Variables opcionales: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET` (mínimo 32 caracteres).

## Pruebas
```bash
mvn test           # usan H2 en memoria, no necesitan MySQL
```

## Cuentas de prueba (se crean al primer arranque)
| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@tienda.cl | admin123 |
| Vendedor | vendedor@tienda.cl | vende123 |
| Cliente | cliente@tienda.cl | cliente123 |

## Endpoints (`/api/v1`)
- `POST /auth/login`, `/auth/register`, `/auth/refresh`, `GET /auth/me`
- `GET|POST|PUT|DELETE /productos` (lectura pública, escritura ADMIN)
- `GET|POST|PUT|DELETE /categorias` (lectura pública, escritura ADMIN)
- `GET|POST|PUT|DELETE /usuarios` (solo ADMIN)
- `POST /boletas`, `GET /boletas` (ADMIN, VENDEDOR), `GET /boletas/mis-compras`, `GET /boletas/{id}`, `PUT /boletas/{id}/estado`, `DELETE /boletas/{id}` (ADMIN)

## Seguridad
JWT (access 30 min + refresh 7 días), roles ADMIN / VENDEDOR / CLIENTE, contraseñas con BCrypt, CORS restringido al frontend.

## Estructura
`model` · `repository` · `service` · `controller` · `security` · `config` · `dto` · `exception`

## Tallas
Cada producto tiene tallas con stock propio (`producto_talla`). Al crear/editar un producto se envía `tallas: [{talla, stock}]`; al comprar, cada item lleva `{productoId, talla, cantidad}`.
Si ya tenías la base creada antes de las tallas, reiníciala (borra los datos): `docker compose down -v` y luego `docker compose up -d`.
