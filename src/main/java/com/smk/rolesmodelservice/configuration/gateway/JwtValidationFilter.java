package com.smk.rolesmodelservice.configuration.gateway;

import com.smk.rolesmodelservice.dto.Jwt.JwtDto;
import com.smk.rolesmodelservice.service.JwtMarshallerService;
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
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtValidationFilter implements GatewayFilter {
    private static final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final JwtMarshallerService jwtMarshallerService;

    @SneakyThrows
    @Override public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String url = exchange.getRequest().getURI().getPath();

        MultiValueMap<String, HttpCookie> cookies = exchange.getRequest().getCookies();
        JwtDto deserializedJwt;

        // Ищем в Cookie jwt токен
        if (cookies.containsKey("jwt")) {
            // Если он есть и booleanValue не пустой, то десериализуем
            String serializedJwt = Objects.requireNonNull(cookies.getFirst("jwt"), "JWT cookie booleanValue is null").getValue();
            deserializedJwt = jwtMarshallerService.deserialize(serializedJwt);

            //  Проверяем не просрочен ли токен
            if (deserializedJwt.expiresAt().isAfter(ZonedDateTime.now()))
                return sendForbiddenResponse(exchange, "Permission denied. JWT expired"); // Если просрочен
            // Проверяем есть ли разрешение на доступ
            if (hasAccess(exchange.getRequest().getMethod().name(), url, deserializedJwt.privileges(), deserializedJwt.serviceName()))
                return chain.filter(exchange);
            else return sendForbiddenResponse(exchange, "Permission denied."); // если нет разрешения на доступ

        } else return sendUnauthorizedResponse(exchange, "No jwt token. Permission denied"); // Если нет jwt токена
    }

    private boolean hasAccess(String method, String url, List<UUID> privileges, String serviceName) throws FileNotFoundException {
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
                // Проверяем, соответствует ли метод
                if (pathMatcher.match(path.toUpperCase(), url.toUpperCase()))
                    if (methods.contains(method.toUpperCase()) || methods.contains("ALL")) {
                        // Если PERMIT_ALL, то сразу true
                        if (privilegesFromYaml.contains("PERMIT_ALL")) return true;
                        // Проверяем, есть ли у пользователя хотя бы одна из необходимых привилегий
                        for (UUID privilege : privileges)
                            if (privilegesFromYaml.contains(privilege.toString().toUpperCase()))
                                return true; // Доступ разрешен
                    }
            }
        }

        return false; // Доступ запрещен
    }

    // Просто удобный метод который возвращает ошибку типа - 401
    private Mono<Void> sendUnauthorizedResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(message.getBytes())));
    }

    private Mono<Void> sendForbiddenResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.FORBIDDEN);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(message.getBytes())));
    }

}
