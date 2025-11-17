package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.dto.response.order.OrderResponse;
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

    @PostMapping("/user-check-in")
    public ResponseEntity<Void> userCheckIn(@RequestBody Map<String, String> body) {
        String plate = body.get("plate");
        orderService.userCheckIn(plate, null, null);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/user-check-out")
    public ResponseEntity<OrderResponse.UserCheckOutResponse> userCheckout(@RequestBody Map<String, String> body) {
        String plate = body.get("plate");
        OrderResponse.UserCheckOutResponse response =
                orderService.userCheckOut(plate, null, null);
        return ResponseEntity.ok(response);
    }
}
