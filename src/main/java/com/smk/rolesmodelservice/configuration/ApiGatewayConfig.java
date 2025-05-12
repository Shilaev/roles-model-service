package com.smk.rolesmodelservice.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiGatewayConfig {

    @Value("${server.port}")
    private String port;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("roles_model_api_route", r -> r.path("/api/v1/roles-model/{segment}")
                        .filters(f -> f.rewritePath("/api/v1/roles-model/(?<segment>.*)", "/roles-model/${segment}"))
                        .uri("http://localhost:" + port)
                )
                .build();
    }

}
