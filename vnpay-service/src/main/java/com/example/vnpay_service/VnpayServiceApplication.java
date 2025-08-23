package com.example.vnpay_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class VnpayServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(VnpayServiceApplication.class, args);
	}

}
