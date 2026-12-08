# PlayVault

PlayStation Digital Account Storefront built with Spring Boot microservices, MySQL 8.4, Docker Compose, Spring Cloud Gateway, Eureka, and a Vanilla JS SPA.

## 1. Configure environment variables

1. Copy `.env.example` to `.env`.
2. Replace every placeholder with your own strong values.
3. Generate `JWT_SECRET` as Base64-encoded random bytes (at least 32 bytes before Base64 encoding).
4. Generate a separate long random `INTERNAL_SERVICE_TOKEN`.
5. Use a new Gmail App Password if email OTP is enabled. Do not commit `.env`.

Example generation commands (run locally):

```bash
# macOS/Linux: generate a Base64 JWT secret and a separate internal token
openssl rand -base64 48
openssl rand -hex 32
```

## 2. Run with Docker Compose

```bash
docker compose up --build -d
```

| Component | Host port | URL |
| :--- | :--- | :--- |
| Frontend Storefront | `3000` | http://localhost:3000 |
| API Gateway (only public API entry point) | `9090` | http://localhost:9090 |
| Swagger UI (service selector) | `9090` | http://localhost:9090/swagger-ui.html |
| Eureka dashboard | `8761` (localhost only) | http://localhost:8761 |
| MySQL development connection | `3307` (localhost only) | `127.0.0.1:3307` |

Business microservices do not publish host ports. The frontend and Postman must call APIs through the Gateway. The services communicate with each other over the private Docker network and Eureka.

## 3. Security notes

- The Gateway validates JWTs and removes caller-supplied identity/internal-token headers before forwarding.
- The Gateway attaches a private `X-Internal-Service-Token` to downstream requests. Feign clients use the same token for trusted service-to-service calls. Every business service rejects requests without this token.
- Internal endpoints are not exposed as public Gateway routes and are protected by the internal token.
- Only the Gateway publishes a business API port. Do not add `ports` mappings to the business services.
- Passwords, JWT secrets, mail credentials, and the internal token are supplied through `.env` and must never be committed.

## 4. Project structure

```text
playvault/
├── pom.xml
├── docker-compose.yml
├── .env.example
├── database/
├── frontend/
├── api-gateway/
├── eureka-server/
├── user-service/
├── catalog-service/
├── inventory-service/
├── order-service/
├── payment-service/
└── docs/
    ├── PlayVault.postman_collection.json
    ├── OCL_constraints.md
    └── CLEAN_CODE_AND_ARCHITECTURE.md
```

## 5. Useful commands

```bash
docker compose ps
docker compose logs -f api-gateway
docker compose logs -f user-service
docker compose down
```

The MySQL volume is retained by `docker compose down`. Use `docker compose down -v` only if you intentionally want to delete the local database data.
