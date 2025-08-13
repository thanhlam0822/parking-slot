package com.example.parking_lot_service.service;

import com.example.parking_lot_service.dto.request.booking.CreateBookingRequest;
import com.example.parking_lot_service.entity.BookingEntity;
import com.example.parking_lot_service.repository.BookingRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ParkingLotService parkingLotService;

    @Transactional
    public BookingEntity bookParkingLot(Long userId, CreateBookingRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Long parkingLotId = request.getParkingLotId();

        boolean hasFreeSlot = hasFreeSlot(parkingLotId);

        if (!hasFreeSlot) {
            throw new IllegalStateException("Bãi đã hết chỗ");
        }

        //TODO: check user have booking

        BookingEntity booking = BookingEntity.builder()
                .userId(userId)
                .parkingLotId(request.getParkingLotId())
                .timeStartOrder(request.getTimeStartOrder())
                .time(now)
                .duration(request.getDuration())
                .price(request.getPrice())
                .build();

        bookingRepository.save(booking);
        parkingLotService.decreaseAvailableSlots(parkingLotId);
        return booking;
    }

    public boolean hasFreeSlot(Long parkingLotId) {
        return parkingLotService.getAvailableSlots(parkingLotId) > 0;
    }

    //TODO: write job to release available slot when no car parking
}
