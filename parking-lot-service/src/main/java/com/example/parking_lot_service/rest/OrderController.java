package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.dto.request.order.SaveOrderRequestDto;
import com.example.parking_lot_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/order")
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/save-order")
    public void saveOrder(@RequestBody SaveOrderRequestDto requestDto) {
        orderService.saveOrder(requestDto);
    }

    @PostMapping("/get-license-plate")
    public ResponseEntity<Void> handlePlate(@RequestBody Map<String, String> body) {
        String plate = body.get("plate");
        System.err.println("Nhận được biển số: " + plate);
        return ResponseEntity.ok().build();
    }
}
