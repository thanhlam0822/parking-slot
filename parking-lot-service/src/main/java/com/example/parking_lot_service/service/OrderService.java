package com.example.parking_lot_service.service;

import com.example.parking_lot_service.dto.request.parking_lot_revenue.ParkingLotRevenueRequestDto;
import com.example.parking_lot_service.dto.response.CheckoutSuccessDto;
import com.example.parking_lot_service.dto.response.order.OrderResponse;
import com.example.parking_lot_service.entity.BookingEntity;
import com.example.parking_lot_service.entity.OrderEntity;
import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.enums.BookingStatus;
import com.example.parking_lot_service.enums.OrderStatus;
import com.example.parking_lot_service.enums.RevenueType;
import com.example.parking_lot_service.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class OrderService {
    private final OrderRepository orderRepository;
    private final BookingService bookingService;
    private final PriceBlockService priceBlockService;
    private final ParkingLotService parkingLotService;
    private final ParkingLotRevenueService parkingLotRevenueService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderService(@Lazy OrderRepository orderRepository,
                        @Lazy BookingService bookingService,
                        @Lazy PriceBlockService priceBlockService,
                        @Lazy ParkingLotService parkingLotService,
                        @Lazy ParkingLotRevenueService parkingLotRevenueService,
                        @Lazy KafkaTemplate<String, Object> kafkaTemplate) {
        this.orderRepository = orderRepository;
        this.bookingService = bookingService;
        this.priceBlockService = priceBlockService;
        this.parkingLotService = parkingLotService;
        this.parkingLotRevenueService = parkingLotRevenueService;
        this.kafkaTemplate = kafkaTemplate;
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
        long timeStartCallApi = System.currentTimeMillis();
        log.info("START userCheckIn - licensePlate: {}", licensePlate);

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

        long timeEndCallApi = System.currentTimeMillis();
        log.info("END userCheckIn - tổng thời gian: {} ms", timeEndCallApi - timeStartCallApi);
    }

    @Transactional
    public OrderResponse.UserCheckOutResponse userCheckOut(String licensePlate, Long deviceIdIn, Long deviceIdOut) {
        long timeStartCallApi = System.currentTimeMillis();
        log.info("START userCheckOut - licensePlate: {}", licensePlate);


        OrderEntity order = findOrderByLicensePlate(licensePlate);
        BookingEntity booking = findBookingForOrder(order);
        if (booking.getStatus().equals(BookingStatus.COMPLETED)) {
            throw new IllegalStateException(
                    "User already checkout in " + order.getEndTime()
            );
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = booking.getTimeStartOrder();

        ParkingLotEntity parkingLot = parkingLotService.findById(order.getParkingLotId());
        BigDecimal actualFee;
        if (now.isBefore(startTime.plusMinutes(booking.getDuration()))) {
            actualFee = booking.getTotalPrice();
        } else {
            actualFee = priceBlockService.calculateSumParkingFee(
                    startTime,
                    now,
                    order.getParkingLotId(),
                    parkingLot.getPriceDefault()
            );
        }
        BigDecimal paidAmount = booking.getPrice();
        BigDecimal difference = actualFee.subtract(paidAmount);
        BigDecimal finalFee = difference.max(BigDecimal.ZERO);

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
        kafkaTemplate.send("checkout-succeeded-topic", new CheckoutSuccessDto(licensePlate, finalFee, now, booking.getUserId()));
        long timeEndCallApi = System.currentTimeMillis();
        log.info("END userCheckOut - tổng thời gian: {} ms", timeEndCallApi - timeStartCallApi);
        return new OrderResponse.UserCheckOutResponse(licensePlate, finalFee, now);
    }

    private OrderEntity findOrderByLicensePlate(String licensePlate) {
        return orderRepository.findByLicensePlateAndStatus(licensePlate, OrderStatus.ACTIVE)
                .orElseThrow(() -> new IllegalArgumentException("Order not found for license plate: " + licensePlate));
    }

    private BookingEntity findBookingForOrder(OrderEntity order) {
        return bookingService.findById(order.getBookingId())
                .orElseThrow(() -> new IllegalArgumentException("Booking not found for order: " + order.getId()));
    }

    private void updateOrderAfterCheckout(OrderEntity order, LocalDateTime now, BigDecimal actualFee) {
        order.setEndTime(now);
        order.setFee(actualFee);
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
