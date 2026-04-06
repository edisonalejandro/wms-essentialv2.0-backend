# WMS Essential — Backend

API REST del sistema WMS Essential, desarrollada con Spring Boot 3.2 y Java 21.

## Stack

- **Java 21** (runtime en Docker)
- **Spring Boot 3.2.4**
- **Spring Data JPA + Hibernate**
- **PostgreSQL 15**
- **Flyway** (migraciones de base de datos)
- **JWT** (autenticación)

## Estructura

```
src/main/java/com/wms/essential/
├── controller/         # REST controllers (ADM, RF, opcionales)
├── domain/             # Entidades JPA
├── repository/         # Spring Data repositories
├── service/            # Lógica de negocio
│   ├── rf/             # Servicios para terminal RF
│   ├── salidas/        # Pedidos, picking, despacho
│   ├── entradas/       # Recepción, compras
│   └── opcionales/     # Notificaciones, agenda, etc.
├── security/           # JWT + filtros de seguridad
└── util/               # Helpers (MovimientoHelper, etc.)
```

## Ejecutar con Docker (recomendado)

```bash
cd ../infra
cp .env.example .env   # Editar con tus valores
docker compose up -d
```

## Ejecutar local (requiere Java 21)

```bash
cd backend
./mvnw spring-boot:run
```

> ⚠️ El build con Maven **requiere Java 21**. Si usas Java 25+, usar Docker.

## Endpoints principales

| Módulo | Base URL |
|--------|----------|
| Autenticación | `/api/v1/auth` |
| Admin (ADM) | `/api/v1/adm` |
| Terminal RF | `/api/v1/rf` |
| Notificaciones | `/api/v1/opcionales/notificaciones` |

## Variables de entorno

Ver `../infra/.env.example` para la lista completa.
