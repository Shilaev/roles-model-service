package com.smk.rolesmodelservice.configuration.gateway;

import com.smk.rolesmodelservice.dto.Jwt.JwtDto;
import com.smk.rolesmodelservice.exception_handling.exception.SecurityException;
import com.smk.rolesmodelservice.service.JwtMarshallerService;
import org.springframework.cloud.gateway.filter.factory.AbstractChangeRequestUriGatewayFilterFactory;
import org.springframework.http.HttpCookie;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.UriComponentsBuilder;
import org.yaml.snakeyaml.Yaml;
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
public class DynamicRoutingFilter extends AbstractChangeRequestUriGatewayFilterFactory<DynamicRoutingFilter.Config> {

    private final JwtMarshallerService jwtMarshallerService;

    public DynamicRoutingFilter(JwtMarshallerService jwtMarshallerService) {
        super(Config.class);
        this.jwtMarshallerService = jwtMarshallerService;
    }

    @Override
    protected Optional<URI> determineRequestUri(ServerWebExchange exchange, Config config) {

        MultiValueMap<String, HttpCookie> cookies = exchange.getRequest().getCookies();
        // Ищем в Cookie jwt токен
        if (cookies.containsKey("jwt")) {
            String serializedJwt = Optional.ofNullable(cookies.getFirst("jwt"))
                    .map(HttpCookie::getValue)
                    .orElseThrow(() -> new SecurityException("Отсутствует JWT"));

            JwtDto deserializedJwt = jwtMarshallerService.deserialize(serializedJwt);

            // Проверяем не просрочен ли токен
            if (ZonedDateTime.now().isAfter(deserializedJwt.expiresAt())) {
                throw new SecurityException("JWT просрочен"); // Если просрочен
            }

            InetSocketAddress remoteAddress = exchange.getRequest().getRemoteAddress();
            if (remoteAddress == null) {
                throw new SecurityException("Не удалось определить адрес клиента");
            }
            String sourceHost = remoteAddress.getAddress().getLoopbackAddress().getHostName();
            int sourcePort = remoteAddress.getPort();


            URI newUri = generateListenerRequest(
                    sourceHost,                                // source host
                    sourcePort,                                // source port
                    exchange.getRequest().getURI().getPath(),  // request path
                    exchange.getRequest().getURI().getQuery(), // request query
                    deserializedJwt.namespaceNames()
            );

            return Optional.    of(newUri);
        }

        return Optional.empty();
    }

    private URI generateListenerRequest(String sourceHost, int sourcePort, String sourcePath, String sourceQuery, List<String> namespaceNames) {
        String key = sourceHost + ":" + sourcePort;

        for (String namespace : namespaceNames) {
            String yamlFileLocation = Paths.get("docker", "security", namespace + ".yaml").toAbsolutePath().toString();

            InputStream inputStream;
            try {
                inputStream = new FileInputStream(yamlFileLocation);
            } catch (FileNotFoundException e) {
                throw new RuntimeException("YAML файл не найден: " + yamlFileLocation, e);
            }

            Yaml yaml = new Yaml();
            Map<String, Object> securityMappingYaml = yaml.load(inputStream);
            if (securityMappingYaml == null) {
                continue; // если файл пустой или невалидный, пропускаем
            }

            Map<String, Object> securityMap = (Map<String, Object>) securityMappingYaml.get("security");
            if (securityMap == null) {
                continue;
            }

            List<List<String>> addressMappingList = (List<List<String>>) securityMap.get("address-mapping");
            if (addressMappingList == null) {
                continue;
            }

            for (List<String> addressPair : addressMappingList) {
                if (addressPair.size() != 2) {
                    // Можно выбросить исключение или пропустить
                    continue;
                }

                String source = addressPair.get(0);
                String listener = addressPair.get(1);

                if (!key.equals(source)) {
                    continue;
                }

                String[] splitted = listener.split(":");
                if (splitted.length != 2) {
                    throw new IllegalArgumentException("Неверный URI формат: " + listener);
                }

                String listenerHost = splitted[0];
                int listenerPort;
                try {
                    listenerPort = Integer.parseInt(splitted[1]);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Неверный порт: " + splitted[1]);
                }

                URI uri = UriComponentsBuilder.newInstance()
                        .scheme("http")
                        .host(listenerHost)
                        .port(listenerPort)
                        .path(sourcePath)
                        .query(sourceQuery)
                        .build(true)
                        .toUri();

                return uri; // возвращаем первый найденный URI
            }
        }

        // Если ни один URI не найден, можно вернуть null или выбросить исключение
        return null;
    }




    public static class Config {

}

}
