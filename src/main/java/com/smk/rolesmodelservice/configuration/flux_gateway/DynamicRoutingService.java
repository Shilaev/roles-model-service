package com.smk.rolesmodelservice.configuration.flux_gateway;

import com.smk.rolesmodelservice.dto.Jwt.JwtDto;
import com.smk.rolesmodelservice.service.JwtMarshallerService;
import org.springframework.http.HttpCookie;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;
import org.yaml.snakeyaml.Yaml;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class DynamicRoutingService {

    private final JwtMarshallerService jwtMarshallerService;
    private final Yaml yaml = new Yaml();

    public DynamicRoutingService(JwtMarshallerService jwtMarshallerService) {
        this.jwtMarshallerService = jwtMarshallerService;
    }

    public Mono<URI> determineRequestUri(ServerHttpRequest request, String path) {
        return Mono.justOrEmpty(request.getCookies().getFirst("jwt"))
                .switchIfEmpty(Mono.error(new SecurityException("Отсутствует JWT")))
                .map(HttpCookie::getValue)
                .map(jwtMarshallerService::deserialize)
                .flatMap(jwt -> {
                    if (ZonedDateTime.now().isAfter(jwt.expiresAt())) {
                        return Mono.error(new SecurityException("JWT просрочен"));
                    }
                    InetSocketAddress remoteAddress = request.getRemoteAddress();
                    if (remoteAddress == null) {
                        return Mono.error(new SecurityException("Не удалось определить адрес клиента"));
                    }
                    String sourceHost = normalizeIp(remoteAddress.getAddress().getHostAddress());

                    return Flux.fromIterable(jwt.namespaceNames())
                            .concatMap(namespace -> {
                                Path yamlPath = Paths.get("docker", "security", namespace + ".yaml").toAbsolutePath();
                                Map<String, Object> securityMap;
                                try (InputStream in = Files.newInputStream(yamlPath)) {
                                    Map<String, Object> yamlRoot = yaml.load(in);
                                    if (yamlRoot == null) return Mono.empty();
                                    securityMap = (Map<String, Object>) yamlRoot.get("security");
                                    if (securityMap == null) return Mono.empty();
                                } catch (IOException e) {
                                    return Mono.empty();
                                }

                                List<List<String>> addressMappingList = (List<List<String>>) securityMap.get("address-mapping");
                                if (addressMappingList == null) return Mono.empty();

                                return Flux.fromIterable(addressMappingList)
                                        .filter(mapping -> mapping.stream().anyMatch(addr -> addr.equals(sourceHost)))
                                        .map(mapping -> {
                                            String[] hostPort = mapping.get(1).split(":");
                                            if (hostPort.length != 2) {
                                                throw new IllegalArgumentException("Неверный URI формат: " + mapping.get(1));
                                            }
                                            return UriComponentsBuilder.newInstance()
                                                    .scheme("http")
                                                    .host(hostPort[0])
                                                    .port(Integer.parseInt(hostPort[1]))
                                                    .path(path)
                                                    .query(request.getURI().getQuery())
                                                    .build(true)
                                                    .toUri();
                                        })
                                        .next();
                            })
                            .next()
                            .switchIfEmpty(Mono.error(new RuntimeException("Не найден URI назначения")));
                });
    }

    private String normalizeIp(String ip) {
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            return "localhost";
        }
        if (ip.startsWith("::ffff:")) { // IPv4-mapped IPv6 address
            return ip.substring(7);
        }
        return ip;
    }
}
