package com.example.parking_lot_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "app.storage")
public class FileStorageProperties {
    private String uploadDir;
    private String resourcePath;
}