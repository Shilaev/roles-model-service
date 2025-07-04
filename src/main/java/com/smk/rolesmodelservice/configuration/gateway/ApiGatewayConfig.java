package com.smk.rolesmodelservice.configuration.gateway;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractChangeRequestUriGatewayFilterFactory;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.server.ServerWebExchange;

import java.net.URI;
import java.util.Map;
import java.util.Optional;

@Configuration
public class ApiGatewayConfig {

    @Value("${server.port}")
    private String port;
    private final JwtValidationFilter jwtValidationFilter;
    private final DynamicRoutingFilter dynamicRoutingFilter;

    @Autowired
    public ApiGatewayConfig(JwtValidationFilter jwtValidationFilter, DynamicRoutingFilter dynamicRoutingFilter) {
        this.jwtValidationFilter = jwtValidationFilter;
        this.dynamicRoutingFilter = dynamicRoutingFilter;
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("dynamic_route", r -> r.path("/api/v1/roles-model/**")
                        .filters(f -> f
                                .filter(jwtValidationFilter)
                                .filter(dynamicRoutingFilter.apply(new DynamicRoutingFilter.Config()))
                        )
                        .uri("no://op")
                )
                .build();
    }

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.addAllowedOrigin("*");
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsWebFilter(source);
    }


    //                .route("dynamic_route", r -> r.path("/api/v1/roles-model/**")
//                        .filters(f -> f
//                                .rewritePath("/api/v1/roles-model/(?<segment>.*)", "/roles-model/${segment}")
//                                .filter(jwtValidationFilter)
//                                .filter(dynamicRoutingFilter)
//                        )
//                        .uri("http://postman-echo.com")
//                )
}
