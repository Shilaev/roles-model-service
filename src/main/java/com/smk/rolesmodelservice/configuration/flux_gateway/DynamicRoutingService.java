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
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Paths;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class DynamicRoutingService {

    private final JwtMarshallerService jwtMarshallerService;

    public DynamicRoutingService(JwtMarshallerService jwtMarshallerService) {
        this.jwtMarshallerService = jwtMarshallerService;
    }

    public Mono<URI> determineRequestUri(ServerHttpRequest request, String path) {
        MultiValueMap<String, HttpCookie> cookies = request.getCookies();

        if (!cookies.containsKey("jwt")) {
            return Mono.error(new SecurityException("Отсутствует JWT"));
        }

        String serializedJwt = Optional.ofNullable(cookies.getFirst("jwt"))
                .map(HttpCookie::getValue)
                .orElseThrow(() -> new SecurityException("Отсутствует JWT"));

        JwtDto deserializedJwt = jwtMarshallerService.deserialize(serializedJwt);

        if (ZonedDateTime.now().isAfter(deserializedJwt.expiresAt())) {
            return Mono.error(new SecurityException("JWT просрочен"));
        }

        InetSocketAddress remoteAddress = request.getRemoteAddress();
        if (remoteAddress == null) {
            return Mono.error(new SecurityException("Не удалось определить адрес клиента"));
        }
        String sourceHost = remoteAddress.getAddress().getLoopbackAddress().getHostName();
        int sourcePort = remoteAddress.getPort();

        String key = sourceHost + ":" + sourcePort;

        return Flux.fromIterable(deserializedJwt.namespaceNames())
                .concatMap(namespace -> {
                    String yamlFileLocation = Paths.get("docker", "security", namespace + ".yaml").toAbsolutePath().toString();
                    InputStream inputStream;
                    try {
                        inputStream = new FileInputStream(yamlFileLocation);
                    } catch (FileNotFoundException e) {
                        return Mono.empty();
                    }

                    Yaml yaml = new Yaml();
                    Map<String, Object> securityMappingYaml = yaml.load(inputStream);
                    if (securityMappingYaml == null) return Mono.empty();

                    Map<String, Object> securityMap = (Map<String, Object>) securityMappingYaml.get("security");
                    if (securityMap == null) return Mono.empty();

                    List<List<String>> addressMappingList = (List<List<String>>) securityMap.get("address-mapping");
                    if (addressMappingList == null) return Mono.empty();

                    return Flux.fromIterable(addressMappingList)
                            .filter(addressPair -> addressPair.size() == 2)
                            .filter(addressPair -> key.equals(addressPair.get(0)))
                            .map(addressPair -> {
                                String listener = addressPair.get(1);
                                String[] splitted = listener.split(":");
                                if (splitted.length != 2)
                                    throw new IllegalArgumentException("Неверный URI формат: " + listener);
                                String listenerHost = splitted[0];
                                int listenerPort = Integer.parseInt(splitted[1]);

                                return UriComponentsBuilder.newInstance()
                                        .scheme("http")
                                        .host(listenerHost)
                                        .port(listenerPort)
                                        .path(path)
                                        .query(request.getURI().getQuery())
                                        .build(true)
                                        .toUri();
                            })
                            .next(); // возвращаем первый найденный URI
                })
                .next()
                .switchIfEmpty(Mono.error(new RuntimeException("Не найден URI назначения")));
    }
}
