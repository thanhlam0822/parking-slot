package com.example.api_gateway.service;

import com.example.api_gateway.entity.ApiRoute;
import com.example.api_gateway.repository.ApiRouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApiRouteService {
    private final ApiRouteRepository apiRouteRepository;

    public List<ApiRoute> getRoutes() {
        return apiRouteRepository.findAll();
    }

    public ApiRoute create(ApiRoute apiRoute) {
        return apiRouteRepository.save(apiRoute);
    }
}
