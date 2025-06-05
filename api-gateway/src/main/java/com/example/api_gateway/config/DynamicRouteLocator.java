package com.example.api_gateway.config;

import com.example.api_gateway.entity.ApiRoute;
import com.example.api_gateway.service.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DynamicRouteLocator implements RouteLocator {

    private final RedisService redisService;

    private final RouteLocatorBuilder builder;

    @Override
    public Flux<Route> getRoutes() {
        List<ApiRoute> routes = redisService.getCachedRoutes();
        RouteLocatorBuilder.Builder routeBuilder = builder.routes();
        for (ApiRoute route : routes) {
            routeBuilder.route(route.getRouteIdentifier(), r -> r
                    .path(route.getPath())
                    .and()
                    .uri(route.getUri())
            );
        }
        return routeBuilder.build().getRoutes();
    }
}
