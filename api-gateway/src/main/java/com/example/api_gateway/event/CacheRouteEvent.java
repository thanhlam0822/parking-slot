package com.example.api_gateway.event;

import com.example.api_gateway.entity.ApiRoute;
import com.example.api_gateway.service.ApiRouteService;
import com.example.api_gateway.service.RedisService;
import io.micrometer.common.lang.NonNullApi;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@NonNullApi
@Slf4j
public class CacheRouteEvent implements ApplicationListener<ApplicationReadyEvent> {
    private final RedisService redisService;
    private final ApiRouteService apiRouteService;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        log.info("Start cache route");
        List<ApiRoute> routes = apiRouteService.getRoutes();
        redisService.cacheRoutes(routes);
        log.info("Finish cache route");
    }
}
