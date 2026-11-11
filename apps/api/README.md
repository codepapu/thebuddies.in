# thebuddies-api

Spring Boot 3 · Java 21 · Flyway · Security · springdoc

## Run (local H2 — no Docker)

```bash
cd apps/api
./mvnw spring-boot:run
# or:
mvn spring-boot:run
```

**Auto-restart:** `spring-boot-devtools` is on for the `local` profile. After you change Java/resources, **compile** (Cursor/IDE “Java: Force Java Compilation” or `mvn -q compile`) — the running server restarts by itself. Raw `.java` edits alone are not enough until classes land in `target/classes`.

- Health: http://localhost:8080/api/v1/health  
- Swagger: http://localhost:8080/swagger-ui.html  

Profile `local` (default): in-memory H2 + in-memory OTP; OTP printed in API logs (no Mailpit required).

Bootstrap admin email: `admin@thebuddies.in` (override `APP_BOOTSTRAP_ADMIN_EMAIL`).

### Auth smoke

1. `POST /api/v1/auth/email/request-otp` `{"email":"admin@thebuddies.in"}`  
2. Copy OTP from API logs  
3. `POST /api/v1/auth/email/verify-otp` → `accessToken`  
4. `PUT /api/v1/me` with Bearer → set `displayName`  
5. `POST /api/v1/me/submit-verification`  
6. `POST /api/v1/admin/profiles/{id}/verify` (ADMIN)

Google: set `APP_GOOGLE_ENABLED=true` + `GOOGLE_CLIENT_*` on **docker** profile → `/oauth2/authorization/google`.

## Run with Docker infra

```bash
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=docker
```
