package com.smk.rolesmodelservice.configuration.gateway;

import com.smk.rolesmodelservice.dto.Jwt.JwtDto;
import com.smk.rolesmodelservice.exception_handling.exception.SecurityException;
import com.smk.rolesmodelservice.service.JwtMarshallerService;
import io.netty.handler.codec.http.Cookie;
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
import java.util.*;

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
            String serializedJwt = Optional.ofNullable(cookies.getFirst("jwt"))
                    .map(HttpCookie::getValue)
                    .orElseThrow(() -> new SecurityException("Отсутствует JWT"));


            deserializedJwt = jwtMarshallerService.deserialize(serializedJwt);

            //  Проверяем не просрочен ли токен
            if (deserializedJwt.expiresAt().isAfter(ZonedDateTime.now()))
                return Mono.error(new SecurityException("JWT просрочен")); // Если просрочен
            // Проверяем есть ли разрешение на доступ
            if (hasAccess(exchange.getRequest().getMethod().name(), url, deserializedJwt.privileges(), deserializedJwt.serviceName()))
                return chain.filter(exchange);
            else return Mono.error(new SecurityException("Недостаточно прав")); // если нет разрешения на доступ

        } else return Mono.error(new SecurityException("Отсутствует JWT")); // Если нет jwt токена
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
}
