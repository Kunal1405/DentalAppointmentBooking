package com.Kunal.ApiGateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()

                //  Auth Microservice
                .route("auth-service", r -> r.path("/auth/**")
                        .uri("lb://AUTH-SERVICE"))

                //  Appointment Service (Command + Query merged)
                .route("appointment-service", r -> r.path(
                                "/command/**",
                                "/query/**"
                        )
                        .uri("lb://APPOINTMENT-SERVICE"))

                .build();
    }
}
