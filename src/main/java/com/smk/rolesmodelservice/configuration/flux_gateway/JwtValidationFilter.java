package com.smk.rolesmodelservice.configuration.flux_gateway;

import com.smk.rolesmodelservice.dto.Jwt.JwtDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.ReadPrivilegeDto;
import com.smk.rolesmodelservice.service.JwtMarshallerService;
import com.smk.rolesmodelservice.service.RolesModelService;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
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
@Order(Ordered.HIGHEST_PRECEDENCE)
public class JwtValidationFilter implements WebFilter {

    private final JwtMarshallerService jwtMarshallerService;
    private final RolesModelService rolesModelService;
    private static final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtValidationFilter(JwtMarshallerService jwtMarshallerService, RolesModelService rolesModelService) {
        this.jwtMarshallerService = jwtMarshallerService;
        this.rolesModelService = rolesModelService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        if (exchange.getRequest().getMethod() == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }

        String url = exchange.getRequest().getURI().getPath();
        if (pathMatcher.match("/roles-model/auth/first-initialization", url)) {
            return chain.filter(exchange);
        }
        MultiValueMap<String, HttpCookie> cookies = exchange.getRequest().getCookies();

        HttpHeaders headers = exchange.getRequest().getHeaders();

//        if (!cookies.containsKey("jwt")) {
//            return Mono.error(new SecurityException("Отсутствует JWT"));
//        }

//        String serializedJwt = Optional.ofNullable(cookies.getFirst("jwt"))
//                .map(HttpCookie::getValue)
//                .orElseThrow(() -> new SecurityException("Отсутствует JWT"));

        String serializedJwt = Optional.ofNullable(headers.getFirst("jwt"))
                .orElseThrow(() -> new SecurityException("Отсутствует JWT"));


        JwtDto deserializedJwt = jwtMarshallerService.deserialize(serializedJwt);

        if (ZonedDateTime.now().isAfter(deserializedJwt.expiresAt())) {
            return Mono.error(new SecurityException("JWT просрочен"));
        }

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
        String rootNamespace = "root-namespaceId";
        Mono<ReadPrivilegeDto> rootPrivilegeMono = rolesModelService.getPrivilegesByTitle("ROOT_ADMIN");

        return rootPrivilegeMono.flatMap(
                readPrivilegeDto -> {
                    if (namespaceNames.contains(rootNamespace) && privileges.contains(readPrivilegeDto.id()))
                        return Mono.just(Boolean.TRUE);
                    else return Mono.just(Boolean.FALSE);
                }
        );
    }

    private Mono<Boolean> hasAccess(String method, String url, List<UUID> privileges, List<String> namespaceNames) {
        return Flux.fromIterable(namespaceNames)
                .flatMap(namespace -> {
                    String yamlFileLocation = Paths.get("security", namespace + ".yaml").toAbsolutePath().toString();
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
}
