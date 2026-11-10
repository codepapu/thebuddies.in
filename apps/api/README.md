# thebuddies-api

Spring Boot 3 · Java 21 · Flyway · Security · springdoc

## Run (local H2 — no Docker)

```bash
cd apps/api
./mvnw spring-boot:run
# or:
mvn spring-boot:run
```

- Health: http://localhost:8080/api/v1/health  
- Swagger: http://localhost:8080/swagger-ui.html  

Profile `local` (default): in-memory H2, Redis/Mail/OAuth autoconfig off.

## Run with Docker infra

```bash
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=docker
```
