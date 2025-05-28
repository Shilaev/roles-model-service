package com.smk.rolesmodelservice.configuration;

import com.smk.rolesmodelservice.JwtValidationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

@Configuration
public class ApiGatewayConfig {

    @Value("${server.port}")
    private String port;
    private final JwtValidationFilter jwtValidationFilter;

    @Autowired
    public ApiGatewayConfig(JwtValidationFilter jwtValidationFilter) {
        this.jwtValidationFilter = jwtValidationFilter;
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
//                .route("roles_model_api_route", r -> r.path("/api/v1/roles-model/{segment}")
//                        .filters(f -> f.rewritePath("/api/v1/roles-model/(?<segment>.*)", "/roles-model/${segment}")
//                                .filter(new JwtValidationFilter()))
//                        .uri("http://localhost:" + port)
//                )
                .route("roles-model-service-client", r -> r.path("/test-api/**")
                        .filters(f -> f.filter(jwtValidationFilter))
                        .uri("http://localhost:" + 9090)
                )
                .build();
    }

//       .route("backend", r -> r.path("/api/**")
//            .filters(f -> f.filter(new JwtValidationFilter()))
//            .uri("http://ui4vs-back:8080"))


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
}
