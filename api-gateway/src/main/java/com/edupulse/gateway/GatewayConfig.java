package com.edupulse.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions.lb;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;

@Configuration
public class GatewayConfig {

    @Bean
    public RouterFunction<ServerResponse> studentRoute() {
        return route("student-service")
                .route(RequestPredicates.path("/students").or(RequestPredicates.path("/students/**")), http())
                .filter(lb("student-service"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> attendanceRoute() {
        return route("attendance-service")
                .route(RequestPredicates.path("/attendance").or(RequestPredicates.path("/attendance/**")), http())
                .filter(lb("attendance-service"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> resultRoute() {
        return route("result-service")
                .route(RequestPredicates.path("/results").or(RequestPredicates.path("/results/**")), http())
                .filter(lb("result-service"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> authRoute() {
        return route("auth-service")
                .route(RequestPredicates.path("/auth").or(RequestPredicates.path("/auth/**")), http())
                .filter(lb("auth-service"))
                .build();
    }
}
