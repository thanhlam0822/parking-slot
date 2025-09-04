package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.dto.request.order.SaveOrderRequestDto;
import com.example.parking_lot_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/order")
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/save-order")
    public void saveOrder(@RequestBody SaveOrderRequestDto requestDto) {
        orderService.saveOrder(requestDto);
    }
}
