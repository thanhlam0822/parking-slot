package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.dto.request.booking.CreateBookingRequest;
import com.example.parking_lot_service.dto.response.booking.BookingDetail;
import com.example.parking_lot_service.dto.response.booking.GetBookingByStatusProjection;
import com.example.parking_lot_service.enums.BookingStatus;
import com.example.parking_lot_service.security.CustomUserDetails;
import com.example.parking_lot_service.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/booking")
public class BookingController {
    private final BookingService bookingService;

    @GetMapping("/find-active-booking")
    public ResponseEntity<Page<GetBookingByStatusProjection>> findActiveBooking(@RequestParam int page,
                                                                                @RequestParam int size,
                                                                                @RequestParam BookingStatus bookingStatus,
                                                                                  @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(bookingService.findActiveBooking(
                page,
                size,
                bookingStatus,
                currentUser.getUserId()));
    }

    @GetMapping("/get-booking-detail")
    public ResponseEntity<BookingDetail> getBookingDetail(@RequestParam String code) {
        return ResponseEntity.ok(bookingService.getBookingDetail(code));
    }

    @PostMapping("/book-parking-lot")
    public String bookParkingLot(@RequestBody CreateBookingRequest request,
                                 @AuthenticationPrincipal CustomUserDetails currentUser) {
        return bookingService.bookParkingLot(request, currentUser.getUserId());
    }
}
