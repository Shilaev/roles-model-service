package com.smk.rolesmodelservice;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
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

@Slf4j @Component
public class JwtValidationFilter implements GatewayFilter {
    private static final AntPathMatcher pathMatcher = new AntPathMatcher();


    @SneakyThrows
    @Override public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String url = exchange.getRequest().getURI().getPath();

        MultiValueMap<String, HttpCookie> cookies = exchange.getRequest().getCookies();


        if (cookies.containsKey("jwt"))
            if (hasAccess(exchange.getRequest().getMethod().name(), url, List.of("admin", "sia-user"), "ui4vs"))
                return chain.filter(exchange);
            else return sendUnauthorizedResponse(exchange, "Permission denied.");
        else return sendUnauthorizedResponse(exchange, "No jwt token. Permission denied");
    }

    private boolean hasAccess(String method, String url, List<String> privileges, String serviceName) throws FileNotFoundException {
        String yamlFileLocation = Paths.get("docker", "security", serviceName + ".yaml").toAbsolutePath().toString();
        InputStream inputStream = new FileInputStream(yamlFileLocation);

        Yaml yaml = new Yaml();
        Map<String, Object> securityMappingYaml = yaml.load(inputStream);

        // Достаем все из security
        Map<String, Object> securityMap = (Map<String, Object>) securityMappingYaml.get("security");
        // Достаем все по ключу paths
        List<Map<String, Object>> pathList = (List<Map<String, Object>>) securityMap.get("privilege-mapping");

        // Проходимся по каждому пути
        for (Map<String, Object> pathMap : pathList) {
            List<String> paths = (List<String>) pathMap.get("path");
            List<String> methods = (List<String>) pathMap.get("methods");
            List<String> privilegesFromYaml = (List<String>) pathMap.get("privileges");

            // Проверяем, соответствует ли URL одному из путей
            for (String path : paths) {
                if (pathMatcher.match(path.toUpperCase(), url.toUpperCase())) {
                    // Проверяем, соответствует ли метод
                    if (methods.contains(method.toUpperCase()) || methods.contains("ALL")) {
                        // Если доступно всем, то сразу true
                        if (privilegesFromYaml.contains("PERMIT_ALL")) return true;
                        // Проверяем, есть ли у пользователя хотя бы одна из необходимых привилегий
                        for (String privilege : privileges) {
                            if (privilegesFromYaml.contains(privilege.toUpperCase())) {
                                return true; // Доступ разрешен
                            }
                        }
                    }
                }
            }
        }

        return false; // Доступ запрещен
    }


    private Mono<Void> sendUnauthorizedResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(message.getBytes())));
    }

}
