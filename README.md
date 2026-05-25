# Financial API

Arquitectura de microservicios para consulta y gestión de clientes y productos financieros, compuesta por un BFF, dos microservicios de negocio y un servidor de autorización OAuth2. El proyecto está preparado para ejecutarse en local desde VS Code o de forma contenerizada con Docker Compose.

## Resumen ejecutivo

Financial API expone una experiencia unificada para consultar clientes y sus productos financieros. El BFF recibe peticiones desde Postman o cualquier cliente HTTP, valida autenticación mediante JWT, desencripta el identificador del cliente y orquesta llamadas a los microservicios de dominio para devolver una respuesta consolidada.

El diseño separa responsabilidades de forma explícita:

- `ms-auth` emite tokens OAuth2 con `client_credentials`.
- `ms-cliente` gestiona el catálogo de clientes.
- `ms-productos` gestiona los productos financieros asociados a cada cliente.
- `bff` centraliza la autenticación, encriptación y composición de respuestas.

## Objetivos del proyecto

- Demostrar una arquitectura orientada a microservicios con responsabilidades bien definidas.
- Implementar un BFF como punto de entrada único para el frontend o para pruebas funcionales.
- Asegurar comunicación entre servicios mediante HTTP y tokens de acceso.
- Persistir información con MySQL y migraciones gestionadas por Flyway.
- Facilitar ejecución local y despliegue en contenedores con la misma base de código.

## Arquitectura

```mermaid
flowchart LR
    P[Postman / Cliente HTTP] --> BFF[BFF :8080]
    BFF --> AUTH[ms-auth :8083]
    BFF --> CLIENTE[ms-cliente :8081]
    BFF --> PRODUCTOS[ms-productos :8082]
    CLIENTE --> MYSQL[(MySQL)]
    PRODUCTOS --> MYSQL
```

### Flujo principal

1. El cliente obtiene un `access_token` desde `ms-auth`.
2. El cliente llama al BFF con `Authorization: Bearer <token>`.
3. El BFF valida el JWT.
4. El BFF desencripta el `codigoUnico` recibido.
5. El BFF consulta `ms-cliente` y `ms-productos`.
6. El BFF devuelve una respuesta unificada con datos del cliente y sus productos.

## Módulos

| Módulo | Descripción | Puerto |
|---|---|---:|
| `ms-auth` | Authorization Server OAuth2 para emitir tokens | 8083 |
| `ms-cliente` | CRUD y consulta de clientes | 8081 |
| `ms-productos` | Consulta de productos financieros por cliente | 8082 |
| `bff` | Punto de entrada único y orquestación | 8080 |

## Tecnologías principales

- Java
- Spring Boot
- Spring Security
- Spring Authorization Server
- Spring WebFlux en el BFF
- Spring Data JPA
- Flyway
- MySQL 8
- Docker y Docker Compose
- Maven
- OpenAPI / Swagger
- JUnit 5
- Lombok
- MapStruct

## Requisitos previos

Para ejecutar el proyecto en local o en Docker necesitas:

- JDK instalado.
- Maven disponible o ejecución desde VS Code.
- Docker y Docker Compose para el despliegue contenerizado.
- VS Code con la extensión Spring Boot Dashboard para iniciar módulos individuales en local.
- Postman para validar los endpoints.

## Estructura del repositorio

```text
financial-api/
├── bff/
├── ms-auth/
├── ms-cliente/
├── ms-productos/
├── postman/
├── docker-compose.yml
├── pom.xml
├── DATOS_PRUEBA.sql
└── README.md
```

## Configuración por entorno

El proyecto está preparado para usar la misma base de código en dos escenarios:

- Local: los servicios usan `localhost`.
- Docker: los servicios se comunican por nombre interno de contenedor.

Variables relevantes:

- `APP_MS_CLIENTE_URL`
- `APP_MS_PRODUCTOS_URL`
- `APP_AUTH_URL`
- `APP_AUTH_JWKS_URI`
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

## Ejecución local

### Opción recomendada

1. Deja Docker apagado, salvo que quieras usar solo MySQL como contenedor.
2. Inicia `ms-auth`, `ms-cliente`, `ms-productos` y `bff` desde el Spring Boot Dashboard.
3. Verifica que cada servicio esté arriba en su puerto correspondiente.
4. Usa Postman para consumir los endpoints.

### Orden de arranque sugerido

1. `ms-auth`
2. `ms-cliente`
3. `ms-productos`
4. `bff`

### Base de datos para local

Si no tienes MySQL instalado localmente, puedes levantar solo la base de datos con Docker:

```bash
docker compose up -d mysql
```

Después de eso, los microservicios pueden seguir corriendo desde VS Code y apuntar a `localhost:3306`.

## Ejecución con Docker Compose

Para levantar todo el stack en contenedores:

```bash
docker compose up --build -d
```

Servicios expuestos en el host:

- BFF: `http://localhost:8080`
- ms-cliente: `http://localhost:8081`
- ms-productos: `http://localhost:8082`
- ms-auth: `http://localhost:8083`
- MySQL: `localhost:3306`

### Detener el entorno

```bash
docker compose down
```

## Endpoints principales

### BFF

- `POST /auth/token` genera token JWT.
- `POST /api/encrypt` encripta un texto de prueba.
- `GET /api/cliente-productos/{codigoUnicoEncriptado}` consulta cliente y productos.
- `GET /health` health check.

### ms-cliente

- `POST /api/clientes` crea un cliente.
- `GET /api/clientes/{codigoUnico}` consulta un cliente.
- `GET /api/clientes/health` health check.

### ms-productos

- `POST /api/productos/cliente/{codigoUnico}` crea un producto.
- `GET /api/productos/cliente/{codigoUnico}` consulta productos de un cliente.
- `GET /api/productos/health` health check.

### ms-auth

- `POST /oauth2/token` emite tokens para `client_credentials`.
- `GET /oauth2/jwks` expone las claves públicas para validación del JWT.

## Uso con Postman

La colección y el ambiente de Postman están en la carpeta `postman/`.

Flujo recomendado:

1. Generar `access_token` contra `ms-auth`.
2. Generar `encrypted_code` usando el request de encriptación o el preset de pruebas.
3. Consumir `GET /api/cliente-productos/{encrypted_code}` en el BFF.

### Archivos

- [postman/Financial-API.postman_collection.json](postman/Financial-API.postman_collection.json)
- [postman/Financial-API-Environment.postman_environment.json](postman/Financial-API-Environment.postman_environment.json)

## Estados HTTP relevantes

### BFF

- `200 OK` cuando la consulta cliente + productos es exitosa.
- `400 Bad Request` cuando el código no puede desencriptarse.
- `401 Unauthorized` cuando el JWT es inválido o expiró.
- `403 Forbidden` cuando no llega un Bearer token válido.
- `502 Bad Gateway` cuando falla una dependencia downstream.

### ms-cliente

- `201 Created` al crear un cliente.
- `404 Not Found` si no existe el cliente consultado.
- `409 Conflict` si el `codigoUnico` o `numeroDocumento` ya existe.

## Persistencia y migraciones

Cada microservicio con base de datos usa Flyway para gestionar el esquema.

- `ms-cliente` trabaja sobre la base `financial_api_cliente`.
- `ms-productos` trabaja sobre la base `financial_api_productos`.

Los scripts de migración se ejecutan automáticamente al iniciar el servicio.

## Seguridad

- El BFF protege las rutas `/api/**` con Spring Security.
- `ms-auth` actúa como Authorization Server.
- Los servicios consumidos por el BFF usan JWT Bearer para autenticación M2M.
- El flujo de pruebas usa tokens generados por `ms-auth`.

## Pruebas

Ejecuta pruebas unitarias y de integración desde Maven o desde el IDE:

```bash
mvn test
```

Para compilar sin ejecutar pruebas:

```bash
mvn clean compile -DskipTests
```

## Troubleshooting

### Error de conexión a MySQL

Si ves `Communications link failure`, verifica que MySQL esté arriba y que el puerto `3306` esté disponible.

### Spring Boot Dashboard no muestra ms-auth

Recarga la ventana de VS Code. El módulo `ms-auth` debe estar incluido en el `pom.xml` raíz como módulo Maven.

### 404 en la consulta de cliente + productos

Si la respuesta es `404`, revisa primero que el BFF esté apuntando a `ms-auth` en `localhost:8083` cuando trabajas en local.

### 500 al crear cliente

Si recibes `409 Conflict` o `500`, valida que el `codigoUnico` y el `numeroDocumento` no estén repetidos.

### Token inválido

Si recibes `403 Forbidden`, confirma que el header `Authorization` lleve un token emitido por `ms-auth`.

## Buenas prácticas implementadas

- Separación de responsabilidades por módulo.
- BFF como capa de orquestación.
- Autenticación centralizada con OAuth2.
- Validación de duplicados en cliente.
- Respuestas HTTP más precisas para facilitar diagnóstico.
- Configuración por variables de entorno para local y Docker.

## Próximos pasos sugeridos

- Agregar tests de integración para el flujo completo BFF -> microservicios.
- Externalizar secretos a variables de entorno o archivos `.env`.
- Unificar versión de Java y Spring Boot entre módulos si se desea mayor homogeneidad.
- Añadir observabilidad con trazas distribuidas y métricas.

## Autor

Proyecto desarrollado como demostración de arquitectura de microservicios con Spring Boot.

## Licencia

Sin licencia específica declarada.
