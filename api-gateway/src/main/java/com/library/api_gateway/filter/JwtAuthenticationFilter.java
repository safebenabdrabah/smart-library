package com.library.api_gateway.filter;

import com.library.api_gateway.util.JwtUtil;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        // public routes
        if (path.startsWith("/auth/")) {
            ServerHttpRequest clean = request.mutate()
                    .headers(h -> {
                        h.remove("X-User-Name");
                        h.remove("X-User-Role");
                    })
                    .build();
            return chain.filter(exchange.mutate().request(clean).build());
        }

        // only loan-service may call them
        if (path.matches("/books/\\d+/(borrow|return)")) {
            return reject(exchange, HttpStatus.FORBIDDEN);
        }

        //everything else needs token
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return reject(exchange, HttpStatus.UNAUTHORIZED);
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            return reject(exchange, HttpStatus.UNAUTHORIZED);
        }

        String username = jwtUtil.extractUsername(token);
        String role = jwtUtil.extractRole(token);

        // role rules
        if (requiresAdmin(method, path) && !"ADMIN".equals(role)) {
            return reject(exchange, HttpStatus.FORBIDDEN);
        }

        ServerHttpRequest mutated = request.mutate()
                .headers(h -> {
                    h.set("X-User-Name", username);
                    h.set("X-User-Role", role);
                })
                .build();

        return chain.filter(exchange.mutate().request(mutated).build());
    }

    private boolean requiresAdmin(HttpMethod method, String path) {
        // books: anyone can read, only ADMIN can create / update / delete
        if (path.startsWith("/books")) {
            return !HttpMethod.GET.equals(method);
        }
        // list of ALL loans: ADMIN only (users use /loans/my)
        if (path.equals("/loans") && HttpMethod.GET.equals(method)) {
            return true;
        }
        return false;
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
