package com.example.api_gateway.rest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CheckHealthResource {
    @GetMapping("/check-health")
    public String checkHealth() {
        return "OK!!!!!";
    }

}
