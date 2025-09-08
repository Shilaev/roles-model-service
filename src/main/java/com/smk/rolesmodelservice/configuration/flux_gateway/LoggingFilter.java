package com.smk.rolesmodelservice.configuration.flux_gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Slf4j @Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class LoggingFilter implements WebFilter {
    @Override public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {

//        log.info("Request method: {}", exchange.getRequest().getMethod());
//        log.info("Request header: {}", exchange.getRequest().getHeaders());
//
//        log.info("Response method: {}", exchange.getRequest().getMethod());
//        log.info("Response header: {}", exchange.getRequest().getHeaders());
//
//        log.info("jwt: {}", exchange.getRequest().getHeaders().getFirst("jwt"));

        return chain.filter(exchange);
    }
}
