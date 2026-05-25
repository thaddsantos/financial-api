## Arquitectura del proyecto

### Diagrama de despliegue (resumen runtime)

```mermaid
flowchart LR
    P[Postman / Cliente HTTP] --> BFF[BFF :8080]
    BFF --> AUTH[ms-auth :8083]
    BFF --> CLIENTE[ms-cliente :8081]
    BFF --> PRODUCTOS[ms-productos :8082]
    CLIENTE --> MYSQL[(MySQL :3306)]
    PRODUCTOS --> MYSQL
```

### Diagrama de componentes y capas

```mermaid
flowchart TB
  %% Edge / Client layer
  Client["Clientes\n(Postman, Navegador, APP)"]

  %% API / Gateway layer
  BFF["BFF\n(WebFlux\nSpring Security)\n:8080"]

  %% Auth and services layer
  Auth["ms-auth\n(OAuth2\nJWKS)\n:8083"]
  Servicios["Microservicios\n(ms-cliente, ms-productos)\n:8081-8082"]

  %% Data layer
  DB[("MySQL\n:3306")]

  Client -->|HTTPS / REST| BFF
  BFF -->|Validación JWT (JWKS)| Auth
  BFF -->|Llamadas WebClient| Servicios
  Servicios -->|JPA / Flyway| DB
  Auth -->|Config / Tokens| DB

  subgraph Infra [Infraestructura]
    DOCKER["Docker Compose\n(red de contenedores)"]
    DOCKER -.-> BFF
    DOCKER -.-> Auth
    DOCKER -.-> Servicios
    DOCKER -.-> DB
  end

  classDef svc fill:#f8f9fa,stroke:#2b6cb0,stroke-width:1px;
  class BFF,Auth,Servicios svc
```

### Secuencia para `GET /api/cliente-productos/{codigoEncriptado}`

```mermaid
sequenceDiagram
  participant Client as Cliente (Postman)
  participant BFF as BFF
  participant Auth as ms-auth
  participant CLI as ms-cliente
  participant PROD as ms-productos

  Client->>BFF: GET /api/cliente-productos/{encryptedCode} (Bearer token)
  BFF->>Auth: (optional) Validate token against /oauth2/jwks
  BFF->>BFF: Decrypt `encryptedCode` (AES + URL-safe Base64)
  BFF->>Auth: Request client_credentials token (service account)
  Auth-->>BFF: access_token (JWT)
  BFF->>CLI: GET /clientes/{codigoUnico} (Authorization: Bearer <token>)
  CLI-->>BFF: Cliente JSON
  BFF->>PROD: GET /productos?clienteId=... (Authorization: Bearer <token>)
  PROD-->>BFF: Productos JSON
  BFF->>Client: 200 OK (merged response: cliente + productos)
```

### Componentes y responsabilidades

- `bff`: Punto de entrada público. Valida JWT, desencripta valores, orquesta llamadas a microservicios y agrega respuestas.
- `ms-auth`: Authorization Server (client_credentials). Emite tokens JWT y publica JWKS en `/oauth2/jwks`.
- `ms-cliente`: Servicio de clientes — persistencia en MySQL, migraciones con Flyway.
- `ms-productos`: Servicio de productos — persistencia en MySQL, migraciones con Flyway.
- `postman/`: Colección y entorno para pruebas end-to-end.
- `docker-compose.yml`: Orquesta los contenedores y define variables de entorno para cada servicio.

### Variables de entorno importantes

- `APP_MS_CLIENTE_URL` — URL base de `ms-cliente` (ej. http://ms-cliente:8081)
- `APP_MS_PRODUCTOS_URL` — URL base de `ms-productos` (ej. http://ms-productos:8082)
- `APP_AUTH_URL` — URL base de `ms-auth` (ej. http://ms-auth:8083)
- `APP_AUTH_JWKS_URI` — JWKS endpoint (ej. http://ms-auth:8083/oauth2/jwks)

### Buenas prácticas y notas

- No incluir secretos ni archivos `.env` en el repo. Añadir `*.env` a `.gitignore`.
- Usar URL-safe Base64 para parámetros en path (`EncryptionUtil` ya lo hace).
- Para desarrollo local, puedes ejecutar todo con `docker compose up --build -d` y probar con la colección `postman/`.

---

Archivo generado automáticamente para documentar la arquitectura del proyecto.
