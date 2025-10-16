package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.dto.request.price_block.GetPriceInfoRequestDto;
import com.example.parking_lot_service.service.PriceBlockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/price-block")
@RequiredArgsConstructor
public class PriceBlockController {
    private final PriceBlockService priceBlockService;

    @PostMapping("/get-price-info-when-booking")
    public ResponseEntity<Map<String, BigDecimal>> getPriceInfoWhenBooking(@RequestBody GetPriceInfoRequestDto requestDto) {
        return ResponseEntity.ok(priceBlockService.getPriceInfoWhenBooking(requestDto));
    }
}
