package com.techie.microservices.gateway.routes;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.server.mvc.filter.CircuitBreakerFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;
import org.springframework.web.servlet.function.HandlerFilterFunction;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;

import java.net.URI;

import static org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions.setPath;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;

@Configuration
public class Routes {

    @Value("${user.service.url}")
    private String userServiceUrl;
    @Value("${project.service.url}")
    private String projectServiceUrl;
    @Value("${matching.service.url}")
    private String matchingServiceUrl;
    @Value("${contribution.service.url}")
    private String contributionServiceUrl;
    @Value("${mentorship.service.url}")
    private String mentorshipServiceUrl;

    @Bean
    public RouterFunction<ServerResponse> userServiceRoute() {
        return GatewayRouterFunctions.route("user_service")
                .route(RequestPredicates.path("/api/users/**"), HandlerFunctions.http(userServiceUrl))
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("userServiceCircuitBreaker",
                        URI.create("forward:/fallbackRoute")))
                .filter(userHeaderFilter())
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> userServiceSwaggerRoute() {
        return GatewayRouterFunctions.route("user_service_swagger")
                .route(RequestPredicates.path("/aggregate/user-service/v3/api-docs"), HandlerFunctions.http(userServiceUrl))
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("userServiceSwaggerCircuitBreaker",
                        URI.create("forward:/fallbackRoute")))
                .filter(setPath("/api-docs"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> projectServiceRoute() {
        return GatewayRouterFunctions.route("project_service")
                .route(RequestPredicates.path("/api/projects/**"), HandlerFunctions.http(projectServiceUrl))
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("projectServiceCircuitBreaker",
                        URI.create("forward:/fallbackRoute")))
                .filter(userHeaderFilter())
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> projectServiceSwaggerRoute() {
        return GatewayRouterFunctions.route("project_service_swagger")
                .route(RequestPredicates.path("/aggregate/project-service/v3/api-docs"), HandlerFunctions.http(projectServiceUrl))
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("projectServiceSwaggerCircuitBreaker",
                        URI.create("forward:/fallbackRoute")))
                .filter(setPath("/api-docs"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> matchingServiceRoute() {
        return GatewayRouterFunctions.route("matching_service")
                .route(RequestPredicates.path("/api/matching/**"), HandlerFunctions.http(matchingServiceUrl))
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("matchingServiceCircuitBreaker",
                        URI.create("forward:/fallbackRoute")))
                .filter(userHeaderFilter())
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> matchingServiceSwaggerRoute() {
        return GatewayRouterFunctions.route("matching_service_swagger")
                .route(RequestPredicates.path("/aggregate/matching-service/v3/api-docs"), HandlerFunctions.http(matchingServiceUrl))
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("matchingServiceSwaggerCircuitBreaker",
                        URI.create("forward:/fallbackRoute")))
                .filter(setPath("/api-docs"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> contributionServiceRoute() {
        return GatewayRouterFunctions.route("contribution_service")
                .route(RequestPredicates.path("/api/contributions/**"), HandlerFunctions.http(contributionServiceUrl))
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("contributionServiceCircuitBreaker",
                        URI.create("forward:/fallbackRoute")))
                .filter(userHeaderFilter())
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> contributionServiceSwaggerRoute() {
        return GatewayRouterFunctions.route("contribution_service_swagger")
                .route(RequestPredicates.path("/aggregate/contribution-service/v3/api-docs"), HandlerFunctions.http(contributionServiceUrl))
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("contributionServiceSwaggerCircuitBreaker",
                        URI.create("forward:/fallbackRoute")))
                .filter(setPath("/api-docs"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> mentorshipServiceRoute() {
        return GatewayRouterFunctions.route("mentorship_service")
                .route(RequestPredicates.path("/api/mentorship/**"), HandlerFunctions.http(mentorshipServiceUrl))
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("mentorshipServiceCircuitBreaker",
                        URI.create("forward:/fallbackRoute")))
                .filter(userHeaderFilter())
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> mentorshipServiceSwaggerRoute() {
        return GatewayRouterFunctions.route("mentorship_service_swagger")
                .route(RequestPredicates.path("/aggregate/mentorship-service/v3/api-docs"), HandlerFunctions.http(mentorshipServiceUrl))
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("mentorshipServiceSwaggerCircuitBreaker",
                        URI.create("forward:/fallbackRoute")))
                .filter(setPath("/api-docs"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> fallbackRoute() {
        return route("fallbackRoute")
                .GET("/fallbackRoute", request -> ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body("Service Unavailable, please try again later"))
                .build();
    }

    private HandlerFilterFunction<ServerResponse, ServerResponse> userHeaderFilter() {
        return (request, next) -> {
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication instanceof JwtAuthenticationToken jwtAuth) {
                Jwt jwt = jwtAuth.getToken();
                String userId = jwt.getSubject();
                String username = jwt.getClaimAsString("preferred_username");
                String email = jwt.getClaimAsString("email");

                var builder = org.springframework.web.servlet.function.ServerRequest.from(request);
                if (userId != null) {
                    builder.header("X-User-Id", userId);
                }
                if (username != null) {
                    builder.header("X-User-Name", username);
                }
                if (email != null) {
                    builder.header("X-User-Email", email);
                }
                return next.handle(builder.build());
            }
            return next.handle(request);
        };
    }
}
