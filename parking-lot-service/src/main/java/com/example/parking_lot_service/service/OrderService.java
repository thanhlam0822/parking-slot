package com.example.parking_lot_service.service;

import com.example.parking_lot_service.dto.request.parking_lot_revenue.ParkingLotRevenueRequestDto;
import com.example.parking_lot_service.dto.response.order.OrderResponse;
import com.example.parking_lot_service.entity.BookingEntity;
import com.example.parking_lot_service.entity.OrderEntity;
import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.enums.BookingStatus;
import com.example.parking_lot_service.enums.OrderStatus;
import com.example.parking_lot_service.enums.RevenueType;
import com.example.parking_lot_service.repository.OrderRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final BookingService bookingService;
    private final PriceBlockService priceBlockService;
    private final ParkingLotService parkingLotService;
    private final NotificationService notificationService;
    private final ParkingLotRevenueService parkingLotRevenueService;

    public OrderService(@Lazy OrderRepository orderRepository,
                        @Lazy BookingService bookingService,
                        @Lazy PriceBlockService priceBlockService,
                        @Lazy ParkingLotService parkingLotService,
                        @Lazy NotificationService notificationService,
                        @Lazy ParkingLotRevenueService parkingLotRevenueService) {
        this.orderRepository = orderRepository;
        this.bookingService = bookingService;
        this.priceBlockService = priceBlockService;
        this.parkingLotService = parkingLotService;
        this.notificationService = notificationService;
        this.parkingLotRevenueService = parkingLotRevenueService;
    }

    public Optional<OrderEntity> findByBookingId(Long bookingId) {
        return orderRepository.findByBookingId(bookingId);
    }

    public void saveOrder(String licensePlate,
                          Long deviceIdIn,
                          Long deviceIdOut,
                          Long bookingId,
                          Long parkingLotId) {
        OrderEntity orderEntity = OrderEntity
                .builder()
                .licensePlate(licensePlate)
                .startTime(LocalDateTime.now())
                .deviceIdIn(deviceIdIn)
                .deviceIdOut(deviceIdOut)
                .parkingLotId(parkingLotId)
                .fee(new BigDecimal(0))
                .bookingId(bookingId)
                .status(OrderStatus.ACTIVE)
                .build();
        orderRepository.save(orderEntity);
    }

    @Transactional
    public void userCheckIn(String licensePlate, Long deviceIdIn, Long deviceIdOut) {
        BookingEntity booking = bookingService.findByLicensePlate(licensePlate)
                .orElseThrow(() -> new IllegalArgumentException("No booking found for license plate today: " + licensePlate));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = booking.getTimeStartOrder();

        boolean alreadyCheckedIn = findByBookingId(booking.getId()).isPresent();
        if (alreadyCheckedIn) {
            throw new IllegalStateException("Vehicle already checked in for booking ID: " + booking.getId());
        }

        LocalDateTime allowedCheckInTime = startTime.minusMinutes(15);
        if (now.isBefore(allowedCheckInTime)) {
            throw new IllegalStateException(
                    "Too early! You can enter 15 mins before your booking. Start time: " + startTime
            );
        }

        saveOrder(
                licensePlate,
                deviceIdIn,
                deviceIdOut,
                booking.getId(),
                booking.getParkingLotId()
        );
    }


    @Transactional
    public OrderResponse.UserCheckOutResponse userCheckOut(String licensePlate, Long deviceIdIn, Long deviceIdOut) {
        OrderEntity order = findOrderByLicensePlate(licensePlate);
        BookingEntity booking = findBookingForOrder(order);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = booking.getTimeStartOrder();
        LocalDateTime endTime = startTime.plusMinutes(booking.getDuration());
        long overtimeMinutes = calculateOvertimeMinutes(now, endTime);

        ParkingLotEntity parkingLot = parkingLotService.findById(order.getParkingLotId());
        BigDecimal totalFee = calculateTotalFee(startTime, endTime, overtimeMinutes, order, parkingLot);
        BigDecimal finalFee = totalFee.subtract(booking.getPrice());
        updateOrderAfterCheckout(order, now, finalFee);
        parkingLotService.incrementAvailable(order.getParkingLotId());
        updateBooking(booking);

        ParkingLotRevenueRequestDto.SaveRevenueRequestDto saveRevenueRequestDto = ParkingLotRevenueRequestDto
                .SaveRevenueRequestDto
                .builder()
                .parkingLotId(parkingLot.getId())
                .revenueType(RevenueType.CHECKOUT)
                .amount(finalFee)
                .txnRef("CASH-" + System.currentTimeMillis() / 1000)
                .occurredAt(LocalDateTime.now())
                .build();
        parkingLotRevenueService.saveRevenue(saveRevenueRequestDto);

        sendCheckoutSuccessNotification(licensePlate, finalFee, now);
        return new OrderResponse.UserCheckOutResponse(licensePlate, finalFee, now);
    }

    private void sendCheckoutSuccessNotification(String licensePlate, BigDecimal finalFee, LocalDateTime now) {
        String title = "Checkout thành công";
        String message = String.format(
                "Xe %s đã rời bãi lúc %s, phí %,.0f VND. Cảm ơn quý khách!",
                licensePlate,
                now.format(DateTimeFormatter.ofPattern("HH:mm")),
                finalFee
        );

        notificationService.sendPushNotification(
                "e6rNOLnWSGiFm6zIpk7_MK:APA91bEalxkppCSKisHG2TmsfrNjnJwqxD2Stv4kC53UMAkSRMHh9oG27Rk-Y8P0uSxr7zKK-F7Vl3NbFDSdsMC8Vn0WPPFlnippENq3lUldMh5RwRM37Ks",
                title,
                message
        );
    }

    private OrderEntity findOrderByLicensePlate(String licensePlate) {
        return orderRepository.findByLicensePlateAndStatus(licensePlate, OrderStatus.ACTIVE)
                .orElseThrow(() -> new IllegalArgumentException("Order not found for license plate: " + licensePlate));
    }

    private BookingEntity findBookingForOrder(OrderEntity order) {
        return bookingService.findById(order.getBookingId())
                .orElseThrow(() -> new IllegalArgumentException("Booking not found for order: " + order.getId()));
    }

    private long calculateOvertimeMinutes(LocalDateTime now, LocalDateTime endTime) {
        if (!now.isAfter(endTime)) return 0;
        return Duration.between(endTime, now).toMinutes();
    }

    private BigDecimal calculateTotalFee(
            LocalDateTime startTime,
            LocalDateTime endTime,
            long overtimeMinutes,
            OrderEntity order,
            ParkingLotEntity parkingLot
    ) {
        LocalDateTime adjustedEndTime = endTime.plusMinutes(overtimeMinutes);
        return priceBlockService.calculateSumParkingFee(
                startTime,
                adjustedEndTime,
                order.getParkingLotId(),
                parkingLot.getPriceDefault()
        );
    }

    private void updateOrderAfterCheckout(OrderEntity order, LocalDateTime now, BigDecimal finalFee) {
        order.setEndTime(now);
        order.setFee(finalFee);
        order.setStatus(OrderStatus.COMPLETED);
        orderRepository.save(order);
    }

    private void updateBooking(BookingEntity entity) {
        entity.setStatus(BookingStatus.COMPLETED);
        bookingService.updateBooking(entity);
    }

    public BigDecimal totalOrderPriceToday(List<Long> parkingLotIds) {
        return orderRepository.totalOrderPriceToday(parkingLotIds);
    }

    public Long totalTrafficInOut(List<Long> parkingLotIds) {
        return orderRepository.totalTrafficInOut(parkingLotIds);
    }
}
