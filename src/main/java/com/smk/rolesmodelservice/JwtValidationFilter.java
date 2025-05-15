package com.smk.rolesmodelservice;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ServerWebExchange;
import org.yaml.snakeyaml.Yaml;
import reactor.core.publisher.Mono;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@Component
public class JwtValidationFilter implements GatewayFilter {
    private static final AntPathMatcher pathMatcher = new AntPathMatcher();


    @SneakyThrows
    @Override public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String url = exchange.getRequest().getURI().getPath();

        MultiValueMap<String, HttpCookie> cookies = exchange.getRequest().getCookies();

        if (cookies.containsKey("jwt"))
            if (hasAccess(exchange.getRequest().getMethod().name(), url, List.of("admin", "sia-user")))
                return chain.filter(exchange);
            else return sendUnauthorizedResponse(exchange, "Permission denied.");
        else return sendUnauthorizedResponse(exchange, "No jwt token. Permission denied");
    }

    private boolean hasAccess(String method, String url, List<String> privileges) throws FileNotFoundException {
        String yamlFileLocation = Paths.get("docker", "security", "ui4vs.yaml").toAbsolutePath().toString();
        InputStream inputStream = new FileInputStream(yamlFileLocation);

        Yaml yaml = new Yaml();
        Map<String, Object> data = yaml.load(inputStream);

        for (String privilege : privileges) {
            Map<String, Object> privilegesMap = (Map<String, Object>) data.get("privileges");

            if (privilegesMap.containsKey(privilege.toLowerCase())) {
                Map<String, Object> privilegeMap = (Map<String, Object>) privilegesMap.get(privilege.toLowerCase());

                if (privilegeMap.containsKey(method.toLowerCase())) {
                    List<String> methodMap = (List<String>) privilegeMap.get(method.toLowerCase());

                    if (methodMap.stream().anyMatch(p -> pathMatcher.match(p.toLowerCase(), url.toLowerCase())))
                        return true;
                }
            }
        }

        return false;
    }

    private Mono<Void> sendUnauthorizedResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(message.getBytes())));
    }

}
