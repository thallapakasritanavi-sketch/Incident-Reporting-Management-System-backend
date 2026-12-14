# Incident Reporting Management System (Backend)

Spring Boot REST API backend for reporting, tracking, and resolving incidents with MongoDB Atlas persistence, JWT authentication, role-based access control (`REPORTER` and `RESOLVER`), Swagger/OpenAPI documentation, and strict non-downgrading priority enforcement.

## Tech Stack

- **Java 17**
- **Spring Boot 3.5.7** (Web, Security, Data MongoDB, Validation)
- **MongoDB Atlas**
- **JWT (`io.jsonwebtoken` / JJWT 0.12.6)**
- **Swagger / OpenAPI 3 (`springdoc-openapi-starter-webmvc-ui` 2.8.9)**
- **Maven**

## User Roles & Permissions

| Role | Capabilities |
|---|---|
| `REPORTER` | Register, log in, report incidents (`POST /api/incidents`), view own incidents (`GET /api/incidents/my`), view own incident by ID (`GET /api/incidents/{id}`) |
| `RESOLVER` | Register, log in, view all incidents (`GET /api/incidents`), view any incident by ID (`GET /api/incidents/{id}`), update incident status, notes, details, and priority (`PUT /api/incidents/{id}`) |

## Critical Business Rule

**Incident priority must never decrease once set.**

Priority order: `LOW < MEDIUM < HIGH < CRITICAL`.

- Increasing or keeping the same priority (`LOW -> MEDIUM`, `MEDIUM -> HIGH`, `HIGH -> CRITICAL`, `HIGH -> HIGH`) is **accepted**.
- Any attempt to lower priority (`CRITICAL -> HIGH`, `HIGH -> LOW`, `MEDIUM -> LOW`) is **rejected** in `IncidentService` with HTTP `400 Bad Request`.

## API Endpoints

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register a `REPORTER` or `RESOLVER` account |
| `POST` | `/api/auth/login` | Public | Authenticate and receive a JWT Bearer token |
| `POST` | `/api/incidents` | `REPORTER` | Report a new incident |
| `GET` | `/api/incidents/my` | `REPORTER` | List incidents reported by the current user |
| `GET` | `/api/incidents` | `RESOLVER` | List all reported incidents |
| `GET` | `/api/incidents/{id}` | `REPORTER` (own) / `RESOLVER` (any) | Retrieve a single incident |
| `PUT` | `/api/incidents/{id}` | `RESOLVER` | Update incident status, priority, or resolution notes |

## Database Collections (MongoDB)

- **`users`**: `id`, `name`, `email` (unique index), `password` (BCrypt hash), `role` (`REPORTER` | `RESOLVER`), `createdAt`
- **`incidents`**: `id`, `title`, `description`, `priority` (`LOW` | `MEDIUM` | `HIGH` | `CRITICAL`), `status` (`OPEN` | `IN_PROGRESS` | `RESOLVED` | `CLOSED`), `reporterId`, `reporterEmail`, `resolverId`, `resolverEmail`, `resolutionNotes`, `createdAt`, `updatedAt`

## Environment Variables

Configure via `.env` (copied from `.env.example`) or OS environment variables:

- `MONGODB_URI`: MongoDB Atlas connection string (required)
- `JWT_SECRET`: Random HMAC secret key, at least 32 characters (required)
- `JWT_EXPIRATION_MS`: Token expiration in ms (optional, default `86400000`)
- `PORT`: HTTP server port (optional, default `8080`)
- `CORS_ALLOWED_ORIGINS`: Comma-separated allowed origins (optional, default `*`)

## Steps to Run Locally

1. Ensure **JDK 17+** and **Maven** (or Maven Wrapper) are installed.
2. Copy `.env.example` to `.env` and fill in your MongoDB Atlas `MONGODB_URI` and `JWT_SECRET`:
   ```cmd
   copy .env.example .env
   ```
3. Run tests:
   ```cmd
   mvn test
   ```
4. Start the application:
   ```cmd
   mvn spring-boot:run
   ```
5. Open Swagger UI in your browser:
   `http://localhost:8080/swagger-ui/index.html`

## Live Deployment Links

- **Backend URL:** `<add-deployed-backend-url>`
- **Frontend URL:** `<add-deployed-frontend-url>`
