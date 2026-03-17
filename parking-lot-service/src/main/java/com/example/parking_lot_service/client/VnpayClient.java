package com.example.parking_lot_service.client;

import com.example.parking_lot_service.config.FeignClientConfig;
import com.example.parking_lot_service.dto.request.CreatePaymentRequestDto;
import com.example.parking_lot_service.dto.response.CreatePaymentUrlResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = "vnpay-service", configuration = FeignClientConfig.class)
public interface VnpayClient {
    @PostMapping("/vnpay/create-payment-url")
    CreatePaymentUrlResponseDto getPaymentUrl(@RequestBody CreatePaymentRequestDto requestDto);
}
