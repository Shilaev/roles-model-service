package com.smk.rolesmodelservice.configuration;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiGatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("create_user_route", r -> r.path("/api/v1/create-user")
                        .uri("forward:/data/create-user"))

                .route("read_users_route", r -> r.path("/api/v1/read-users")
                        .uri("forward:/data/read-users"))

                .build();
    }
}