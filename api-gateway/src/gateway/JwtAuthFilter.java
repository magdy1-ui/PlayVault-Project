package gateway;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

/** Validates incoming JWTs once at the API Gateway and forwards verified identity headers downstream. */
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String HEADER_USER_ID = "X-User-Id";
    private static final String HEADER_USER_ROLE = "X-User-Role";
    private static final int GATEWAY_FILTER_ORDER = -1;

    private static final String INTERNAL_TOKEN_HEADER = "X-Internal-Service-Token";
    private final SecretKey signingKey;
    private final String internalServiceToken;

    public JwtAuthFilter(@Value("${jwt.secret}") String secret,
                         @Value("${internal.service-token}") String internalServiceToken) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        if (internalServiceToken == null || internalServiceToken.isBlank()) {
            throw new IllegalStateException("INTERNAL_SERVICE_TOKEN must be configured");
        }
        this.internalServiceToken = internalServiceToken;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest incomingRequest = exchange.getRequest();
        if (isInternalPath(incomingRequest.getPath().value())) {
            exchange.getResponse().setStatusCode(HttpStatus.NOT_FOUND);
            return exchange.getResponse().setComplete();
        }
        ServerHttpRequest sanitizedRequest = stripUntrustedIdentityHeaders(incomingRequest);
        boolean isPublicEndpoint = isPublicRoute(incomingRequest);

        String authorizationHeader = incomingRequest.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        Claims verifiedClaims = null;
        if (authorizationHeader != null && authorizationHeader.startsWith(BEARER_PREFIX)) {
            try {
                String token = authorizationHeader.substring(BEARER_PREFIX.length());
                verifiedClaims = Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
            } catch (Exception ex) {
                if (!isPublicEndpoint) {
                    return rejectUnauthorized(exchange, "Invalid or expired token");
                }
            }
        }

        if (verifiedClaims != null) {
            ServerHttpRequest authenticatedRequest = sanitizedRequest.mutate()
                    .header(HEADER_USER_ID, verifiedClaims.getSubject())
                    .header(HEADER_USER_ROLE, verifiedClaims.get("role", String.class))
                    .header(INTERNAL_TOKEN_HEADER, internalServiceToken)
                    .build();
            return chain.filter(exchange.mutate().request(authenticatedRequest).build());
        }

        if (isPublicEndpoint) {
            return chain.filter(exchange.mutate().request(withInternalToken(sanitizedRequest)).build());
        }
        return rejectUnauthorized(exchange, "Missing token");
    }

    private ServerHttpRequest withInternalToken(ServerHttpRequest request) {
        return request.mutate().header(INTERNAL_TOKEN_HEADER, internalServiceToken).build();
    }

    private boolean isInternalPath(String path) {
        return path.equals("/internal") || path.startsWith("/internal/")
                || path.matches("^/(user-service|catalog-service|inventory-service|order-service|payment-service)/internal(/.*)?$");
    }

    private ServerHttpRequest stripUntrustedIdentityHeaders(ServerHttpRequest request) {
        return request.mutate()
                .headers(headers -> {
                    headers.remove(HEADER_USER_ID);
                    headers.remove(HEADER_USER_ROLE);
                    headers.remove(INTERNAL_TOKEN_HEADER);
                })
                .build();
    }

    private boolean isPublicRoute(ServerHttpRequest request) {
        String path = request.getPath().value();
        boolean isGetRequest = request.getMethod() == HttpMethod.GET;
        return path.startsWith("/api/auth/")
                || path.contains("/v3/api-docs")
                || path.contains("/swagger-ui")
                || (isGetRequest && (path.startsWith("/api/games")
                        || path.startsWith("/api/categories")
                        || path.startsWith("/api/product-options")));
    }

    private Mono<Void> rejectUnauthorized(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String errorJson = "{\"status\":401,\"message\":\"" + message + "\"}";
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(errorJson.getBytes(StandardCharsets.UTF_8));
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return GATEWAY_FILTER_ORDER;
    }
}
