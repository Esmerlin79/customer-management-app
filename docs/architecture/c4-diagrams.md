# Diagramas C4 - OrionTek Customer Management System

Este documento contiene los diagramas de arquitectura C4 del sistema de gestión de clientes de OrionTek.

## Nivel 1: Diagrama de Contexto del Sistema

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              CONTEXTO DEL SISTEMA                            │
└─────────────────────────────────────────────────────────────────────────────┘

    ┌──────────────────┐
    │                  │
    │   Usuario Admin  │
    │   [Persona]      │
    │                  │
    │   Gestiona       │
    │   clientes y     │
    │   direcciones    │
    │                  │
    └────────┬─────────┘
             │
             │ 1. Login [POST /auth/login]
             │ 2. Usa API con JWT Token [HTTPS/REST]
             ▼
    ┌──────────────────────────────────────┐
    │                                      │
    │   OrionTek Customer Management       │
    │   [Sistema de Software]              │
    │                                      │
    │   Permite gestionar clientes         │
    │   y sus múltiples direcciones        │
    │   con autenticación JWT              │
    │                                      │
    └──────────────────────────────────────┘
             │
             │ Lee/Escribe [JDBC]
             ▼
    ┌──────────────────────────────────────┐
    │                                      │
    │   PostgreSQL Database                │
    │   [Base de Datos]                    │
    │                                      │
    │   Almacena información de            │
    │   clientes y direcciones             │
    │                                      │
    └──────────────────────────────────────┘
```

## Nivel 2: Diagrama de Contenedores

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           DIAGRAMA DE CONTENEDORES                           │
└─────────────────────────────────────────────────────────────────────────────┘

    ┌──────────────────┐
    │   Usuario Admin  │
    │   [Persona]      │
    └────────┬─────────┘
             │
             │ Hace peticiones API [JSON/HTTPS]
             ▼
┌────────────────────────────────────────────────────────────────────────────┐
│                        OrionTek Customer Management                         │
│  ┌─────────────────────────────────────────────────────────────────────┐  │
│  │                                                                      │  │
│  │                     API Application                                  │  │
│  │                     [Spring Boot 3.2 + Spring Security]              │  │
│  │                                                                      │  │
│  │  Proporciona funcionalidad de gestión de clientes                   │  │
│  │  a través de una API REST con arquitectura CQRS                     │  │
│  │  y autenticación JWT                                                │  │
│  │                                                                      │  │
│  │  ┌────────────────────────────────────────────────────────────┐    │  │
│  │  │ Endpoints disponibles:                                      │    │  │
│  │  │                                                             │    │  │
│  │  │ PÚBLICOS (sin autenticación):                               │    │  │
│  │  │ • POST   /api/v1/auth/login         - Login (obtener JWT)   │    │  │
│  │  │                                                             │    │  │
│  │  │ PROTEGIDOS (requieren JWT):                                 │    │  │
│  │  │ • POST   /api/v1/customers          - Crear cliente         │    │  │
│  │  │ • GET    /api/v1/customers          - Listar clientes       │    │  │
│  │  │ • GET    /api/v1/customers/{id}     - Obtener cliente       │    │  │
│  │  │ • PUT    /api/v1/customers/{id}     - Actualizar cliente    │    │  │
│  │  │ • DELETE /api/v1/customers/{id}     - Eliminar cliente      │    │  │
│  │  │ • GET    /api/v1/customers/search   - Buscar clientes       │    │  │
│  │  │ • POST   /api/v1/customers/{id}/addresses  - Agregar dir.   │    │  │
│  │  │ • PUT    /api/v1/customers/{id}/addresses/{id} - Actualizar │    │  │
│  │  │ • DELETE /api/v1/customers/{id}/addresses/{id} - Eliminar   │    │  │
│  │  └────────────────────────────────────────────────────────────┘    │  │
│  │                                                                      │  │
│  └─────────────────────────────────────────────────────────────────────┘  │
│                                    │                                       │
│                                    │ Lee/Escribe [JPA/Hibernate]           │
│                                    ▼                                       │
│  ┌─────────────────────────────────────────────────────────────────────┐  │
│  │                                                                      │  │
│  │                     PostgreSQL Database                              │  │
│  │                     [PostgreSQL 16]                                  │  │
│  │                                                                      │  │
│  │  Almacena:                                                          │  │
│  │  • Datos de clientes (customers)                                    │  │
│  │  • Direcciones asociadas (addresses)                                │  │
│  │  • Usuarios del sistema (users)                                     │  │
│  │                                                                      │  │
│  └─────────────────────────────────────────────────────────────────────┘  │
│                                                                            │
└────────────────────────────────────────────────────────────────────────────┘
```

## Nivel 3: Diagrama de Componentes

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                          DIAGRAMA DE COMPONENTES                             │
│                          API Application (Spring Boot)                       │
└─────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────┐
│                              INFRASTRUCTURE LAYER                            │
│                                                                              │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                        SECURITY LAYER                                │   │
│  │   ┌─────────────────┐  ┌─────────────────┐  ┌───────────────────┐   │   │
│  │   │ JwtAuthFilter   │  │   JwtService    │  │  SecurityConfig   │   │   │
│  │   │ [Filter]        │  │   [Service]     │  │  [Configuration]  │   │   │
│  │   │                 │  │                 │  │                   │   │   │
│  │   │ Valida JWT en   │  │ Genera/Valida   │  │ Configura rutas   │   │   │
│  │   │ cada request    │  │ tokens JWT      │  │ públicas/privadas │   │   │
│  │   └─────────────────┘  └─────────────────┘  └───────────────────┘   │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                    │                                        │
│                                    ▼ Requests autenticados                  │
│  ┌───────────────┐  ┌───────────────────────┐  ┌───────────────────────┐   │
│  │AuthController │  │   CustomerController  │  │   AddressController   │   │
│  │[REST Controller│  │   [REST Controller]   │  │   [REST Controller]   │   │
│  │               │  │                       │  │                       │   │
│  │ POST /login   │  │   Maneja requests     │  │   Maneja requests     │   │
│  │ Retorna JWT   │  │   HTTP de clientes    │  │   HTTP de direcciones │   │
│  └───────────────┘  └───────────┬───────────┘  └───────────┬───────────┘   │
│                                 │                          │                │
│                                 │ Delega                   │ Delega        │
│                                 ▼                          ▼                │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                        SHARED CQRS INFRASTRUCTURE                    │   │
│  │   ┌─────────────────────┐         ┌─────────────────────┐           │   │
│  │   │     CommandBus      │         │      QueryBus       │           │   │
│  │   │   [Spring Bean]     │         │   [Spring Bean]     │           │   │
│  │   │                     │         │                     │           │   │
│  │   │   Enruta Commands   │         │   Enruta Queries    │           │   │
│  │   │   a sus Handlers    │         │   a sus Handlers    │           │   │
│  │   └─────────┬───────────┘         └─────────┬───────────┘           │   │
│  │             │                               │                        │   │
│  └─────────────┼───────────────────────────────┼────────────────────────┘   │
└────────────────┼───────────────────────────────┼────────────────────────────┘
                 │                               │
                 ▼                               ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                              APPLICATION LAYER                               │
│                                                                              │
│  ┌───────────────────────────────┐    ┌───────────────────────────────┐    │
│  │      COMMAND HANDLERS         │    │       QUERY HANDLERS          │    │
│  │                               │    │                               │    │
│  │  • CreateCustomerHandler      │    │  • GetCustomerByIdHandler     │    │
│  │  • UpdateCustomerHandler      │    │  • ListCustomersHandler       │    │
│  │  • DeleteCustomerHandler      │    │  • SearchCustomersHandler     │    │
│  │  • AddAddressHandler          │    │  • GetAddressesByCustomer     │    │
│  │  • UpdateAddressHandler       │    │    Handler                    │    │
│  │  • DeleteAddressHandler       │    │                               │    │
│  │                               │    │                               │    │
│  │  [Modifican estado]           │    │  [Solo lectura]               │    │
│  └───────────────┬───────────────┘    └───────────────┬───────────────┘    │
│                  │                                    │                     │
│                  │ Usa                                │ Usa                 │
│                  ▼                                    ▼                     │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                            MAPPERS                                   │   │
│  │   ┌─────────────────────┐         ┌─────────────────────┐           │   │
│  │   │   CustomerMapper    │         │   AddressMapper     │           │   │
│  │   │   [MapStruct]       │         │   [MapStruct]       │           │   │
│  │   └─────────────────────┘         └─────────────────────┘           │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                        │                                    │
└────────────────────────────────────────┼────────────────────────────────────┘
                                         │
                                         │ Usa
                                         ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                                DOMAIN LAYER                                  │
│                                                                              │
│  ┌───────────────────────────────────────────────────────────────────────┐ │
│  │                            ENTITIES                                    │ │
│  │                                                                        │ │
│  │  ┌─────────────────────┐         ┌─────────────────────┐              │ │
│  │  │      Customer       │ 1    N  │      Address        │              │ │
│  │  │   [JPA Entity]      │─────────│   [JPA Entity]      │              │ │
│  │  │                     │         │                     │              │ │
│  │  │ • id: UUID          │         │ • id: UUID          │              │ │
│  │  │ • firstName         │         │ • type              │              │ │
│  │  │ • lastName          │         │ • street            │              │ │
│  │  │ • email             │         │ • number            │              │ │
│  │  │ • phone             │         │ • city              │              │ │
│  │  │ • documentType      │         │ • state             │              │ │
│  │  │ • documentNumber    │         │ • country           │              │ │
│  │  │ • companyName       │         │ • postalCode        │              │ │
│  │  │ • status            │         │ • isPrimary         │              │ │
│  │  │ • addresses[]       │         │ • customer          │              │ │
│  │  │ • createdAt         │         │ • createdAt         │              │ │
│  │  │ • updatedAt         │         │ • updatedAt         │              │ │
│  │  └─────────────────────┘         └─────────────────────┘              │ │
│  └───────────────────────────────────────────────────────────────────────┘ │
│                                        │                                    │
│  ┌───────────────────────────────────────────────────────────────────────┐ │
│  │                          REPOSITORIES                                  │ │
│  │                                                                        │ │
│  │  ┌─────────────────────┐         ┌─────────────────────┐              │ │
│  │  │ CustomerRepository  │         │  AddressRepository  │              │ │
│  │  │ [Spring Data JPA]   │         │  [Spring Data JPA]  │              │ │
│  │  └─────────────────────┘         └─────────────────────┘              │ │
│  └───────────────────────────────────────────────────────────────────────┘ │
│                                                                              │
└──────────────────────────────────────────────────────────────────────────────┘
                                         │
                                         │ Persiste/Recupera [JPA/JDBC]
                                         ▼
                              ┌─────────────────────┐
                              │     PostgreSQL      │
                              │     [Database]      │
                              │                     │
                              │  • customers table  │
                              │  • addresses table  │
                              │  • users table      │
                              └─────────────────────┘
```

## Modelo de Datos (ERD)

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                          ENTITY RELATIONSHIP DIAGRAM                         │
└─────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────┐      ┌─────────────────────────────────┐
│            CUSTOMERS                 │      │            ADDRESSES            │
├─────────────────────────────────────┤      ├─────────────────────────────────┤
│ id              UUID      PK        │      │ id              UUID      PK    │
│ first_name      VARCHAR(100)  NN    │      │ customer_id     UUID      FK NN │
│ last_name       VARCHAR(100)  NN    │      │ type            VARCHAR(20) NN  │
│ email           VARCHAR(100)  UQ NN │      │ street          VARCHAR(200) NN │
│ phone           VARCHAR(20)         │      │ number          VARCHAR(20)     │
│ document_type   VARCHAR(50)         │      │ apartment       VARCHAR(100)    │
│ document_number VARCHAR(30)   UQ    │      │ city            VARCHAR(100) NN │
│ company_name    VARCHAR(100)        │      │ state           VARCHAR(100)    │
│ status          VARCHAR(20)   NN    │      │ country         VARCHAR(100) NN │
│ created_at      TIMESTAMP     NN    │      │ postal_code     VARCHAR(20)     │
│ updated_at      TIMESTAMP     NN    │      │ reference       VARCHAR(500)    │
├─────────────────────────────────────┤      │ is_primary      BOOLEAN     NN  │
│ Indexes:                            │      │ created_at      TIMESTAMP   NN  │
│ • idx_customers_email               │      │ updated_at      TIMESTAMP   NN  │
│ • idx_customers_document_number     │      ├─────────────────────────────────┤
│ • idx_customers_status              │      │ Indexes:                        │
│ • idx_customers_full_name           │      │ • idx_addresses_customer_id     │
└───────────────────┬─────────────────┘      │ • idx_addresses_type            │
                    │                         │ • idx_addresses_city            │
                    │ 1                       │ • idx_addresses_country         │
                    │                         │ • idx_addresses_is_primary      │
                    │                         └───────────────────┬─────────────┘
                    │                                             │
                    │                                             │ N
                    │                                             │
                    └─────────────────────────────────────────────┘
                                    1:N Relationship
                              (ON DELETE CASCADE)

┌─────────────────────────────────────┐
│              USERS                  │
├─────────────────────────────────────┤
│ id              UUID      PK        │
│ first_name      VARCHAR(100)  NN    │
│ last_name       VARCHAR(100)  NN    │
│ email           VARCHAR(100)  UQ NN │
│ password        VARCHAR(255)  NN    │
│ role            VARCHAR(20)   NN    │
│ active          BOOLEAN       NN    │
│ created_at      TIMESTAMP     NN    │
│ updated_at      TIMESTAMP     NN    │
├─────────────────────────────────────┤
│ Indexes:                            │
│ • idx_users_email                   │
└─────────────────────────────────────┘

Leyenda:
─────────
PK = Primary Key
FK = Foreign Key
NN = Not Null
UQ = Unique
```

## Flujo de Autenticación JWT

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           JWT AUTHENTICATION FLOW                            │
└─────────────────────────────────────────────────────────────────────────────┘

    ┌──────────────┐                                       ┌──────────────────┐
    │    Client    │                                       │   API Server     │
    └──────┬───────┘                                       └────────┬─────────┘
           │                                                        │
           │  1. POST /api/v1/auth/login                           │
           │     { "email": "admin@oriontek.do",                   │
           │       "password": "admin123" }                        │
           │───────────────────────────────────────────────────────►│
           │                                                        │
           │                                    ┌───────────────────┤
           │                                    │ 2. Validate       │
           │                                    │    credentials    │
           │                                    │    with BCrypt    │
           │                                    └───────────────────┤
           │                                                        │
           │                                    ┌───────────────────┤
           │                                    │ 3. Generate JWT   │
           │                                    │    token with     │
           │                                    │    user data      │
           │                                    └───────────────────┤
           │                                                        │
           │  4. 200 OK                                             │
           │     { "accessToken": "eyJhbG...",                      │
           │       "tokenType": "Bearer",                           │
           │       "expiresIn": 86400000 }                          │
           │◄───────────────────────────────────────────────────────│
           │                                                        │
           │  5. GET /api/v1/customers                              │
           │     Authorization: Bearer eyJhbG...                    │
           │───────────────────────────────────────────────────────►│
           │                                                        │
           │                                    ┌───────────────────┤
           │                                    │ 6. JwtAuthFilter  │
           │                                    │    validates      │
           │                                    │    token          │
           │                                    └───────────────────┤
           │                                                        │
           │  7. 200 OK (customers data)                            │
           │◄───────────────────────────────────────────────────────│
           │                                                        │
           │  8. GET /api/v1/customers (no token or invalid)        │
           │───────────────────────────────────────────────────────►│
           │                                                        │
           │  9. 401 Unauthorized                                   │
           │     { "error": "Invalid or missing authentication      │
           │       token" }                                         │
           │◄───────────────────────────────────────────────────────│
           │                                                        │
```

## Flujo de Datos CQRS

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              CQRS DATA FLOW                                  │
└─────────────────────────────────────────────────────────────────────────────┘

                              ┌──────────────────┐
                              │   HTTP Request   │
                              └────────┬─────────┘
                                       │
                                       ▼
                              ┌──────────────────┐
                              │   Controller     │
                              └────────┬─────────┘
                                       │
                    ┌──────────────────┴──────────────────┐
                    │                                      │
           ┌────────▼────────┐                  ┌─────────▼────────┐
           │  COMMAND PATH   │                  │   QUERY PATH     │
           │  (Write Ops)    │                  │   (Read Ops)     │
           └────────┬────────┘                  └─────────┬────────┘
                    │                                      │
                    ▼                                      ▼
           ┌─────────────────┐                  ┌──────────────────┐
           │   CommandBus    │                  │    QueryBus      │
           └────────┬────────┘                  └─────────┬────────┘
                    │                                      │
                    ▼                                      ▼
           ┌─────────────────┐                  ┌──────────────────┐
           │ CommandHandler  │                  │  QueryHandler    │
           │                 │                  │                  │
           │ • Validations   │                  │ • Fetch data     │
           │ • Business      │                  │ • Transform      │
           │   rules         │                  │ • Return DTO     │
           │ • State changes │                  │                  │
           └────────┬────────┘                  └─────────┬────────┘
                    │                                      │
                    ▼                                      ▼
           ┌─────────────────┐                  ┌──────────────────┐
           │   Repository    │                  │   Repository     │
           │   (Write)       │                  │   (Read)         │
           └────────┬────────┘                  └─────────┬────────┘
                    │                                      │
                    └──────────────────┬───────────────────┘
                                       │
                                       ▼
                              ┌──────────────────┐
                              │    PostgreSQL    │
                              │    Database      │
                              └──────────────────┘
```

## Estructura de Paquetes

```
com.oriontek.customermanagement/
│
├── CustomerManagementApplication.java          # Punto de entrada
│
├── domain/                                      # CAPA DE DOMINIO
│   ├── model/
│   │   ├── Customer.java                        # Entidad Cliente
│   │   ├── CustomerStatus.java                  # Enum de estados
│   │   ├── Address.java                         # Entidad Dirección
│   │   ├── AddressType.java                     # Enum de tipos
│   │   ├── User.java                            # Entidad Usuario (auth)
│   │   └── Role.java                            # Enum de roles (ADMIN, USER)
│   └── repository/
│       ├── CustomerRepository.java              # Repositorio de clientes
│       ├── AddressRepository.java               # Repositorio de direcciones
│       └── UserRepository.java                  # Repositorio de usuarios
│
├── application/                                 # CAPA DE APLICACIÓN
│   ├── customer/
│   │   ├── command/
│   │   │   ├── CreateCustomerCommand.java
│   │   │   ├── UpdateCustomerCommand.java
│   │   │   └── DeleteCustomerCommand.java
│   │   ├── query/
│   │   │   ├── GetCustomerByIdQuery.java
│   │   │   ├── ListCustomersQuery.java
│   │   │   └── SearchCustomersQuery.java
│   │   ├── handler/
│   │   │   ├── CreateCustomerCommandHandler.java
│   │   │   ├── UpdateCustomerCommandHandler.java
│   │   │   ├── DeleteCustomerCommandHandler.java
│   │   │   ├── GetCustomerByIdQueryHandler.java
│   │   │   ├── ListCustomersQueryHandler.java
│   │   │   └── SearchCustomersQueryHandler.java
│   │   ├── dto/
│   │   │   └── CustomerResponse.java
│   │   └── mapper/
│   │       └── CustomerMapper.java
│   └── address/
│       ├── command/
│       │   ├── AddAddressCommand.java
│       │   ├── UpdateAddressCommand.java
│       │   └── DeleteAddressCommand.java
│       ├── query/
│       │   └── GetAddressesByCustomerQuery.java
│       ├── handler/
│       │   ├── AddAddressCommandHandler.java
│       │   ├── UpdateAddressCommandHandler.java
│       │   ├── DeleteAddressCommandHandler.java
│       │   └── GetAddressesByCustomerQueryHandler.java
│       ├── dto/
│       │   └── AddressResponse.java
│       └── mapper/
│           └── AddressMapper.java
│
├── infrastructure/                              # CAPA DE INFRAESTRUCTURA
│   ├── web/
│   │   ├── controller/
│   │   │   ├── AuthController.java              # Autenticación
│   │   │   ├── CustomerController.java
│   │   │   └── AddressController.java
│   │   ├── dto/
│   │   │   ├── request/                         # Request DTOs
│   │   │   │   └── LoginRequest.java
│   │   │   └── response/                        # Response DTOs
│   │   │       └── AuthResponse.java
│   │   └── exception/
│   │       ├── GlobalExceptionHandler.java
│   │       └── ErrorResponse.java
│   ├── security/                                # CAPA DE SEGURIDAD
│   │   ├── JwtService.java                      # Genera/valida JWT
│   │   ├── JwtAuthenticationFilter.java         # Filtro de autenticación
│   │   ├── JwtAuthenticationEntryPoint.java     # Manejo de 401
│   │   ├── SecurityConfig.java                  # Configuración Spring Security
│   │   └── UserDetailsServiceImpl.java          # Carga usuarios
│   └── config/
│       ├── OpenApiConfig.java
│       └── DataSeeder.java                      # Seed de usuario admin
│
└── shared/                                      # COMPONENTES COMPARTIDOS
    ├── cqrs/
    │   ├── Command.java
    │   ├── CommandHandler.java
    │   ├── CommandBus.java
    │   ├── Query.java
    │   ├── QueryHandler.java
    │   ├── QueryBus.java
    │   └── impl/
    │       ├── SpringCommandBus.java
    │       └── SpringQueryBus.java
    └── exception/
        ├── BusinessException.java
        └── ResourceNotFoundException.java
```
