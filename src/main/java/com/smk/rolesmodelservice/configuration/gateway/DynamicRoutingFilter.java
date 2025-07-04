package com.smk.rolesmodelservice.configuration.gateway;

import org.springframework.cloud.gateway.filter.factory.AbstractChangeRequestUriGatewayFilterFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Optional;

@Component
public class DynamicRoutingFilter extends AbstractChangeRequestUriGatewayFilterFactory<DynamicRoutingFilter.Config> {

    public DynamicRoutingFilter() {
        super(Config.class);
    }

    @Override
    protected Optional<URI> determineRequestUri(ServerWebExchange exchange, Config config) {
        String originalPath = exchange.getRequest().getURI().getPath();

        // Пример логики: если путь содержит /api/v1/roles-model, меняем хост и порт
        if (originalPath.startsWith("/api/v1/roles-model")) {
            URI newUri = UriComponentsBuilder.newInstance()
                    .scheme("http")
                    .host("localhost")
                    .port(9090)
                    .path(originalPath)
                    .query(exchange.getRequest().getURI().getQuery())
                    .build(true)
                    .toUri();

            return Optional.of(newUri);
        }

        // Если не нужно менять URI — вернуть пустой Optional, тогда URI не изменится
        return Optional.empty();
    }

    public static class Config {
        // Здесь можно добавить параметры конфигурации фильтра, если нужно
    }
}
