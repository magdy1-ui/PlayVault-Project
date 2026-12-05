# Security hardening notes

## Required local configuration

Copy `.env.example` to `.env` and set all values before starting Docker Compose.

- `MYSQL_ROOT_PASSWORD`: strong local database password.
- `JWT_SECRET`: Base64-encoded random key with at least 32 bytes before encoding.
- `INTERNAL_SERVICE_TOKEN`: a separate long random token used only between the Gateway and trusted services.
- `ADMIN_EMAIL` / `ADMIN_PASSWORD`: credentials for the first seeded administrator.
- `MAIL_USERNAME` / `MAIL_PASSWORD`: optional SMTP credentials used by email OTP password reset.

Do not commit `.env`. If any real credential was committed or shared, rotate it at its provider; deleting the file does not invalidate the old credential.

## Request trust model

1. The browser/Postman sends API requests to the API Gateway only.
2. The Gateway validates JWTs for protected routes, removes caller-supplied `X-User-Id`, `X-User-Role`, and `X-Internal-Service-Token` headers, then attaches verified identity headers and the configured internal token.
3. Every business service checks `X-Internal-Service-Token` before processing a request. Requests without the token receive HTTP 403.
4. Feign clients attach the internal token to service-to-service requests resolved through Eureka.
5. `/internal/**` paths are blocked at the Gateway and are not intended for browser/Postman use.
6. Business service ports are not published on the host. Only the Gateway is the public business API entry point.

The shared internal token is a simple trusted-network credential suitable for this coursework deployment. In a production system, use stronger workload identity/mTLS or a dedicated service-authentication mechanism, rotate the token, and restrict network policies further.

## Payment result consistency

The Payment Service now changes a payment to `SUCCESSFUL` or `FAILED` only after the Order Service accepts the corresponding result. If the Order Service rejects the result or is unavailable, the payment remains `PROCESSING` and the API returns a conflict/service-unavailable response for reconciliation or retry. This avoids reporting a final successful payment while the order remains unpaid. A distributed transaction/outbox workflow would be a stronger production-grade solution.

## Local verification checklist

- Confirm `.env` is ignored by Git and absent from the repository archive.
- Confirm all business service containers have no host `ports` mapping.
- Confirm requests to `/internal/**` through the Gateway return 404.
- Confirm direct requests to a business service without `X-Internal-Service-Token` return 403.
- Confirm normal frontend/Postman requests through the Gateway still work with a valid JWT.
- Confirm role-restricted endpoints return 403 for the wrong role.
