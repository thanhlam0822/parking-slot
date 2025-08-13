package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.dto.request.booking.CreateBookingRequest;
import com.example.parking_lot_service.entity.BookingEntity;
import com.example.parking_lot_service.security.CustomUserDetails;
import com.example.parking_lot_service.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/booking")
public class BookingController {
    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingEntity> bookParkingLot(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                        @RequestBody CreateBookingRequest request) {
        return ResponseEntity.ok(bookingService.bookParkingLot(userDetails.getUserId(), request));
    }
}
