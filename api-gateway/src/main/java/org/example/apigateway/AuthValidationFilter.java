package org.example.apigateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class AuthValidationFilter implements GlobalFilter, Ordered {

    private final WebClient webClient;

    public AuthValidationFilter(@Value("${auth.validate-url}") String authUrl) {
        this.webClient = WebClient.create(authUrl);
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        ServerHttpRequest clean = request.mutate()
                .headers(h -> {
                    h.remove("X-User-Name");
                    h.remove("X-User-Role");
                }).build();
        ServerWebExchange cleanExchange = exchange.mutate().request(clean).build();

        boolean isPublic = path.equals("/auth/login")
                || path.equals("/auth/register")
                || HttpMethod.OPTIONS.equals(method);
        if (isPublic) {
            return chain.filter(cleanExchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        String query = request.getURI().getRawQuery();
        String uri = query == null ? path : path + "?" + query;

        return webClient.get()
                .uri("/auth/validate")
                .headers(h -> {
                    if (authHeader != null) {
                        h.set(HttpHeaders.AUTHORIZATION, authHeader);
                    }
                    h.set("X-Forwarded-Method", method.name());
                    h.set("X-Forwarded-Uri", uri);
                })
                .exchangeToMono(resp -> {
                    if (resp.statusCode().is2xxSuccessful()) {
                        String name = resp.headers().asHttpHeaders().getFirst("X-User-Name");
                        String role = resp.headers().asHttpHeaders().getFirst("X-User-Role");
                        ServerHttpRequest authed = clean.mutate().headers(h -> {
                            if (name != null) h.set("X-User-Name", name);
                            if (role != null) h.set("X-User-Role", role);
                        }).build();
                        return resp.releaseBody()
                                .then(chain.filter(cleanExchange.mutate().request(authed).build()));
                    }
                    cleanExchange.getResponse().setStatusCode(resp.statusCode());
                    return resp.releaseBody().then(cleanExchange.getResponse().setComplete());
                })
                .onErrorResume(e -> {
                    cleanExchange.getResponse().setStatusCode(HttpStatus.BAD_GATEWAY);
                    return cleanExchange.getResponse().setComplete();
                });
    }

    @Override
    public int getOrder() {
        return -1;
    }
}