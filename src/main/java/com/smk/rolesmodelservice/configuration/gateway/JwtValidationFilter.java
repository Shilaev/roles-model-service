package com.smk.rolesmodelservice.configuration.gateway;

import com.smk.rolesmodelservice.dto.Jwt.JwtDto;
import com.smk.rolesmodelservice.exception_handling.exception.SecurityException;
import com.smk.rolesmodelservice.service.JwtMarshallerService;
import com.smk.rolesmodelservice.service.RolesModelService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpCookie;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ServerWebExchange;
import org.yaml.snakeyaml.Yaml;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.nio.file.AccessDeniedException;
import java.nio.file.Paths;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtValidationFilter implements GatewayFilter, Ordered {
    private static final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final JwtMarshallerService jwtMarshallerService;
    private final RolesModelService rolesModelService;

    @SneakyThrows
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String url = exchange.getRequest().getURI().getPath();

        MultiValueMap<String, HttpCookie> cookies = exchange.getRequest().getCookies();
        if (!cookies.containsKey("jwt")) return Mono.error(new SecurityException("Отсутствует JWT"));

        String serializedJwt = Optional.ofNullable(cookies.getFirst("jwt"))
                .map(HttpCookie::getValue)
                .orElseThrow(() -> new SecurityException("Отсутствует JWT"));

        JwtDto deserializedJwt = jwtMarshallerService.deserialize(serializedJwt);

        if (ZonedDateTime.now().isAfter(deserializedJwt.expiresAt()))
            return Mono.error(new SecurityException("JWT просрочен"));

        return isRootAdmin(deserializedJwt.privileges(), deserializedJwt.namespaceNames())
                .flatMap(isRootAdmin -> {
                    if (isRootAdmin) return chain.filter(exchange);
                    else {
                        return hasAccess(exchange.getRequest().getMethod().name(), url,
                                deserializedJwt.privileges(), deserializedJwt.namespaceNames())
                                .flatMap(hasAccess -> {
                                    if (hasAccess) return chain.filter(exchange);
                                    else return Mono.error(new AccessDeniedException("Access denied"));
                                });
                    }
                });
    }


    private Mono<Boolean> isRootAdmin(List<UUID> privileges, List<String> namespaceNames) {
        String rootNamespace = "root-namespace";
        UUID rootPrivilege = rolesModelService.getPrivilegesByTitle("ROOT_ADMIN").block().id();

        if (namespaceNames.contains(rootNamespace) && privileges.contains(rootPrivilege))
            return Mono.just(Boolean.TRUE);

        else return Mono.just(Boolean.FALSE);
    }

    private Mono<Boolean> hasAccess(String method, String url, List<UUID> privileges, List<String> namespaceNames) {
        return Flux.fromIterable(namespaceNames)
                .flatMap(namespace -> {
                    String yamlFileLocation = Paths.get("docker", "security", namespace + ".yaml").toAbsolutePath().toString();
                    InputStream inputStream;
                    try {
                        inputStream = new FileInputStream(yamlFileLocation);
                    } catch (FileNotFoundException e) {
                        return Mono.error(e);
                    }

                    Yaml yaml = new Yaml();
                    Map<String, Object> securityMappingYaml = yaml.load(inputStream);

                    Map<String, Object> securityMap = (Map<String, Object>) securityMappingYaml.get("security");
                    List<Map<String, Object>> pathList = (List<Map<String, Object>>) securityMap.get("privilege-mapping");

                    return Flux.fromIterable(pathList)
                            .flatMap(pathMap -> {
                                List<String> paths = (List<String>) pathMap.get("path");
                                List<String> methods = (List<String>) pathMap.get("methods");
                                List<String> privilegesFromYaml = (List<String>) pathMap.get("privileges");

                                return Flux.fromIterable(paths)
                                        .filter(path -> pathMatcher.match(path.toUpperCase(), url.toUpperCase()))
                                        .filter(path -> methods.contains(method.toUpperCase()) || methods.contains("ALL"))
                                        .flatMap(path -> {
                                            if (privilegesFromYaml.contains("PERMIT_ALL")) return Mono.just(true);
                                            return Flux.fromIterable(privileges)
                                                    .flatMap(rolesModelService::getPrivilegesById)
                                                    .map(privilege -> privilegesFromYaml.contains(privilege.title().toUpperCase()))
                                                    .any(Boolean::booleanValue);
                                        });
                            })
                            .any(Boolean::booleanValue);
                })
                .any(Boolean::booleanValue);
    }

    @Override public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
