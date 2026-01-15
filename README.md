# OrionTek Customer Management System

Sistema de gestión de clientes para OrionTek que permite administrar clientes con múltiples direcciones.

## Tabla de Contenidos

- [Descripción](#descripción)
- [Arquitectura](#arquitectura)
- [Tecnologías](#tecnologías)
- [Requisitos Previos](#requisitos-previos)
- [Instalación y Ejecución](#instalación-y-ejecución)
- [Endpoints de la API](#endpoints-de-la-api)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Modelo de Datos](#modelo-de-datos)
- [Ejemplos de Uso](#ejemplos-de-uso)

## Descripción

Este proyecto implementa una API REST para la gestión de clientes de OrionTek. Cada cliente puede tener N cantidad de direcciones asociadas. El sistema está diseñado siguiendo principios de arquitectura limpia y el patrón CQRS (Command Query Responsibility Segregation).

### Características principales:

- **CRUD completo** de clientes
- **Gestión de múltiples direcciones** por cliente
- **Autenticación JWT** con Spring Security
- **Búsqueda y filtrado** de clientes
- **Paginación** en listados
- **Validación** de datos de entrada
- **Documentación OpenAPI/Swagger**
- **Containerización** con Docker

## Arquitectura

El sistema implementa el patrón **CQRS (Command Query Responsibility Segregation)** que separa las operaciones de lectura (Queries) de las operaciones de escritura (Commands).


```
┌──────────────────────────────────────────────────────────────┐
│                     HTTP Request                              │
└──────────────────────────┬───────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────────┐
│                      Controller                               │
└───────────────┬──────────────────────────────┬───────────────┘
                │                              │
       ┌────────▼────────┐            ┌───────▼────────┐
       │   CommandBus    │            │    QueryBus    │
       │   (Escritura)   │            │   (Lectura)    │
       └────────┬────────┘            └───────┬────────┘
                │                              │
       ┌────────▼────────┐            ┌───────▼────────┐
       │ CommandHandler  │            │  QueryHandler  │
       └────────┬────────┘            └───────┬────────┘
                │                              │
                └──────────────┬───────────────┘
                               │
                      ┌────────▼────────┐
                      │   PostgreSQL    │
                      └─────────────────┘
```

### Capas de la Arquitectura:

1. **Domain Layer**: Entidades y repositorios
2. **Application Layer**: Commands, Queries, Handlers y Mappers
3. **Infrastructure Layer**: Controllers, configuración y manejo de excepciones
4. **Shared**: Infraestructura CQRS y excepciones comunes

Para más detalles, ver [Diagramas C4](docs/architecture/c4-diagrams.md)

## Tecnologías

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| Java | 21 | Lenguaje de programación |
| Spring Boot | 3.2.1 | Framework base |
| Spring Data JPA | 3.2.1 | Persistencia de datos |
| PostgreSQL | 16 | Base de datos |
| Flyway | 9.22 | Migraciones de BD |
| MapStruct | 1.5.5 | Mapeo de objetos |
| Lombok | 1.18 | Reducción de boilerplate |
| SpringDoc OpenAPI | 2.3.0 | Documentación API |
| Spring Security | 6.2 | Seguridad y autenticación |
| JWT (jjwt) | 0.12.3 | Tokens de autenticación |
| Docker | - | Containerización |
| Maven | 3.9+ | Gestión de dependencias |

## Requisitos Previos

- **Java 21** (JDK)
- **Maven 3.9+**
- **Docker** y **Docker Compose**
- **IntelliJ IDEA** (recomendado) o cualquier IDE compatible

### Verificar instalación:

```bash
java -version   # Debe mostrar versión 21
mvn -version    # Debe mostrar versión 3.9+
docker --version
docker-compose --version
```

## Instalación y Ejecución

### Opción 1: Ejecutar con Docker (Recomendado)

```bash
# 1. Clonar el repositorio
git clone <repository-url>
cd prueba-tecnica

# 2. Iniciar PostgreSQL con Docker
docker-compose up -d postgres

# 3. Compilar el proyecto
./mvnw clean package -DskipTests

# 4. Ejecutar la aplicación
./mvnw spring-boot:run
```

### Opción 2: Ejecutar todo con Docker Compose

```bash
# Construir y ejecutar todos los servicios
docker-compose up --build
```

### Opción 3: Ejecutar desde IntelliJ IDEA

1. Abrir el proyecto en IntelliJ IDEA
2. Esperar a que Maven indexe las dependencias
3. Iniciar PostgreSQL:
   ```bash
   docker-compose up -d postgres
   ```
4. Ejecutar la clase `CustomerManagementApplication.java`

### Verificar que está funcionando:

```bash
# Health check
curl http://localhost:8080/api/actuator/health

# Swagger UI
open http://localhost:8080/api/swagger-ui.html
```

## Endpoints de la API

### Base URL: `http://localhost:8080/api/v1`

### Autenticación (Pública)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/auth/login` | Iniciar sesión y obtener token JWT |

**Usuario por defecto:**
- **Email:** `admin@oriontek.do`
- **Password:** `admin123`

> **Nota:** Todos los endpoints de `/customers` y `/addresses` requieren autenticación. Debes incluir el token JWT en el header `Authorization: Bearer <token>`.

### Customers (Requiere autenticación)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/customers` | Crear nuevo cliente |
| GET | `/customers` | Listar clientes (paginado) |
| GET | `/customers/{id}` | Obtener cliente por ID |
| GET | `/customers/search?keyword=` | Buscar clientes |
| PUT | `/customers/{id}` | Actualizar cliente |
| DELETE | `/customers/{id}` | Eliminar cliente |

### Addresses (Requiere autenticación)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/customers/{customerId}/addresses` | Listar direcciones |
| POST | `/customers/{customerId}/addresses` | Agregar dirección |
| PUT | `/customers/{customerId}/addresses/{addressId}` | Actualizar dirección |
| DELETE | `/customers/{customerId}/addresses/{addressId}` | Eliminar dirección |

### Documentación Interactiva

- **Swagger UI**: http://localhost:8080/api/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api/api-docs

## Estructura del Proyecto

```
prueba-tecnica/
├── src/
│   └── main/
│       ├── java/do/oriontek/customermanagement/
│       │   ├── domain/                 # Entidades y repositorios
│       │   │   ├── model/
│       │   │   └── repository/
│       │   ├── application/            # Lógica de negocio (CQRS)
│       │   │   ├── customer/
│       │   │   │   ├── command/
│       │   │   │   ├── query/
│       │   │   │   ├── handler/
│       │   │   │   ├── dto/
│       │   │   │   └── mapper/
│       │   │   └── address/
│       │   │       └── ... (estructura similar)
│       │   ├── infrastructure/         # Controllers y config
│       │   │   ├── web/
│       │   │   └── config/
│       │   └── shared/                 # Infraestructura CQRS
│       │       ├── cqrs/
│       │       └── exception/
│       └── resources/
│           ├── application.yml
│           └── db/migration/           # Migraciones Flyway
├── docs/
│   └── architecture/
│       └── c4-diagrams.md             # Diagramas de arquitectura
├── docker-compose.yml
├── Dockerfile
├── pom.xml
└── README.md
```

## Modelo de Datos

### Customer (Cliente)

| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | UUID | Identificador único |
| firstName | String | Nombre |
| lastName | String | Apellido |
| email | String | Correo electrónico (único) |
| phone | String | Teléfono |
| documentType | String | Tipo de documento (Cédula, Pasaporte) |
| documentNumber | String | Número de documento (único) |
| companyName | String | Nombre de empresa |
| status | Enum | ACTIVE, INACTIVE, SUSPENDED |
| createdAt | DateTime | Fecha de creación |
| updatedAt | DateTime | Fecha de actualización |

### Address (Dirección)

| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | UUID | Identificador único |
| customerId | UUID | ID del cliente |
| type | Enum | HOME, WORK, BILLING, SHIPPING, OTHER |
| street | String | Calle |
| number | String | Número |
| apartment | String | Apartamento |
| city | String | Ciudad |
| state | String | Provincia/Estado |
| country | String | País |
| postalCode | String | Código postal |
| reference | String | Referencia |
| isPrimary | Boolean | Es dirección principal |
| createdAt | DateTime | Fecha de creación |
| updatedAt | DateTime | Fecha de actualización |

## Ejemplos de Uso

### 1. Autenticarse y obtener token JWT

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@oriontek.do",
    "password": "admin123"
  }'
```

**Respuesta:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "email": "admin@oriontek.do",
  "fullName": "Admin OrionTek"
}
```

### 2. Crear un cliente con direcciones (con token)

```bash
curl -X POST http://localhost:8080/api/v1/customers \
  -H "Authorization: Bearer <tu_token_aqui>" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Juan",
    "lastName": "Pérez",
    "email": "juan.perez@email.com",
    "phone": "+1-809-555-1234",
    "documentType": "Cédula",
    "documentNumber": "001-1234567-8",
    "companyName": "OrionTek SRL",
    "addresses": [
      {
        "type": "WORK",
        "street": "Calle Aida Cartagena Portalatín",
        "number": "6",
        "city": "Santo Domingo",
        "state": "Distrito Nacional",
        "country": "República Dominicana",
        "postalCode": "10101",
        "isPrimary": true
      },
      {
        "type": "HOME",
        "street": "Av. Winston Churchill",
        "number": "123",
        "apartment": "Apt 4B",
        "city": "Santo Domingo",
        "country": "República Dominicana",
        "isPrimary": false
      }
    ]
  }'
```

### 3. Listar clientes con paginación

```bash
curl -H "Authorization: Bearer <tu_token_aqui>" \
  "http://localhost:8080/api/v1/customers?page=0&size=10&status=ACTIVE&sortBy=createdAt&sortDirection=DESC"
```

### 4. Buscar clientes

```bash
curl -H "Authorization: Bearer <tu_token_aqui>" \
  "http://localhost:8080/api/v1/customers/search?keyword=Juan&page=0&size=10"
```

### 5. Agregar una dirección a un cliente

```bash
curl -X POST http://localhost:8080/api/v1/customers/{customerId}/addresses \
  -H "Authorization: Bearer <tu_token_aqui>" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "BILLING",
    "street": "Calle El Conde",
    "number": "100",
    "city": "Santo Domingo",
    "country": "República Dominicana",
    "isPrimary": false
  }'
```

### 6. Actualizar un cliente

```bash
curl -X PUT http://localhost:8080/api/v1/customers/{customerId} \
  -H "Authorization: Bearer <tu_token_aqui>" \
  -H "Content-Type: application/json" \
  -d '{
    "phone": "+1-809-555-9999",
    "status": "ACTIVE"
  }'
```

### Error de autenticación (401 Unauthorized)

Si no envías el token o es inválido:
```json
{
  "timestamp": "2024-01-14T12:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid or missing authentication token"
}
```

## Variables de Entorno

| Variable | Descripción | Default |
|----------|-------------|---------|
| `SPRING_DATASOURCE_URL` | URL de conexión a PostgreSQL | `jdbc:postgresql://localhost:5432/oriontek_customers` |
| `SPRING_DATASOURCE_USERNAME` | Usuario de BD | `oriontek` |
| `SPRING_DATASOURCE_PASSWORD` | Contraseña de BD | `oriontek_secret` |
| `SERVER_PORT` | Puerto del servidor | `8080` |
| `JWT_SECRET_KEY` | Clave secreta para firmar tokens JWT | (valor por defecto en config) |
| `JWT_EXPIRATION` | Tiempo de expiración del token en ms | `86400000` (24 horas) |

## Comandos Útiles

```bash
# Compilar el proyecto
./mvnw clean compile

# Ejecutar tests
./mvnw test

# Empaquetar
./mvnw clean package

# Ejecutar con perfil específico
./mvnw spring-boot:run -Dspring-boot.run.profiles=docker

# Limpiar contenedores Docker
docker-compose down -v

# Ver logs de la aplicación
docker-compose logs -f app

# Ver logs de PostgreSQL
docker-compose logs -f postgres
```
