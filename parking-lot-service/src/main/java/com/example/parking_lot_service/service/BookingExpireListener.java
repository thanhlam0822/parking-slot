package com.example.parking_lot_service.service;

import com.example.parking_lot_service.config.RabbitMQConfig;
import com.example.parking_lot_service.entity.BookingEntity;
import com.example.parking_lot_service.entity.OrderEntity;
import com.example.parking_lot_service.enums.BookingStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingExpireListener {
    private final BookingService bookingService;
    private final OrderService orderService;
    private final ParkingLotService parkingLotService;

    @RabbitListener(queues = RabbitMQConfig.DELAY_QUEUE)
    public void handleReservationExpire(Long bookingId) {

        BookingEntity booking = bookingService.findById(bookingId).orElse(null);
        if (booking == null) return;
        OrderEntity orderEntity = orderService.findByBookingId(bookingId).orElse(null);
        if (orderEntity == null) {
            Long parkingLotId = booking.getParkingLotId();
            booking.setStatus(BookingStatus.CANCEL);
            bookingService.updateBooking(booking);
            parkingLotService.incrementAvailable(parkingLotId);
            log.info("🛑 Booking {} expired, slot released in parking lot id {}", bookingId, parkingLotId);
        }
    }
}
