package com.example.parking_lot_service.service;

import com.example.parking_lot_service.client.AuthClient;
import com.example.parking_lot_service.client.UserClient;
import com.example.parking_lot_service.config.RabbitMQConfig;
import com.example.parking_lot_service.dto.request.booking.CreateBookingRequest;
import com.example.parking_lot_service.dto.response.auth.AuthDto;
import com.example.parking_lot_service.dto.response.booking.BookingDetail;
import com.example.parking_lot_service.dto.response.booking.GetBookingByStatusProjection;
import com.example.parking_lot_service.dto.response.user.UserDto;
import com.example.parking_lot_service.entity.BookingEntity;
import com.example.parking_lot_service.entity.OrderEntity;
import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.enums.BookingStatus;
import com.example.parking_lot_service.repository.BookingRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ParkingLotService parkingLotService;
    private final RabbitTemplate rabbitTemplate;
    private final PriceBlockService priceBlockService;
    private final OrderService orderService;
    private final UserClient userClient;
    private final AuthClient authClient;

    @Transactional
    public void bookParkingLot(CreateBookingRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Long parkingLotId = request.getParkingLotId();
        ParkingLotEntity parkingLotEntity = parkingLotService.findById(parkingLotId);
        boolean hasFreeSlot = hasFreeSlot(parkingLotId);

        if (!hasFreeSlot) {
            throw new IllegalStateException("Bãi đã hết chỗ");
        }

        LocalDateTime timeStartOrder = request.getTimeStartOrder();
        Integer duration = request.getDuration();

        BigDecimal totalMoneyAmount = priceBlockService
                .calculateSumParkingFee(timeStartOrder,
                        timeStartOrder.plusMinutes(duration),
                        parkingLotId,
                        parkingLotEntity.getPriceDefault());

        BigDecimal depositMoneyAmount = priceBlockService.calculateFeeWhenDeposit(totalMoneyAmount);

        BookingEntity booking = BookingEntity.builder()
                .userId(request.getUserId())
                .parkingLotId(parkingLotId)
                .timeStartOrder(timeStartOrder)
                .time(now)
                .duration(request.getDuration())
                .price(depositMoneyAmount)
                .status(BookingStatus.SUCCESS)
                .code(UUID.randomUUID().toString())
                .totalPrice(totalMoneyAmount)
                .licensePlate(request.getLicensePlate())
                .build();

        bookingRepository.save(booking);
        parkingLotService.decreaseAvailableSlots(parkingLotId);
        bookingSlot(timeStartOrder, booking.getId());
    }

    public boolean hasFreeSlot(Long parkingLotId) {
        return parkingLotService.getAvailableSlots(parkingLotId) > 0;
    }

    public void bookingSlot(LocalDateTime timeStartOrder, Long bookingId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime executeTime = timeStartOrder.plusMinutes(2);
        long delayMillis = Duration.between(
                now,
                executeTime
        ).toMillis();

        log.info("BookingId [{}] will delay from [{}] to [{}]",
                bookingId,
                timeStartOrder,
                executeTime
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.DELAY_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                bookingId,
                message -> {
                    message.getMessageProperties().setHeader("x-delay", (int) delayMillis);
                    return message;
                }
        );
    }

    public Optional<BookingEntity> findById(Long id) {
        return bookingRepository.findById(id);
    }

    public void updateBooking(BookingEntity entity) {
        bookingRepository.save(entity);
    }

    public Page<GetBookingByStatusProjection> findActiveBooking(int page,
                                                                int size,
                                                                BookingStatus bookingStatus,
                                                                Long userId) {
        Pageable pageable = PageRequest.of(page - 1, size);
        return bookingRepository.findActiveBooking(bookingStatus, pageable, userId);
    }

    public BookingDetail getBookingDetail(String code) {
        BookingEntity bookingEntity = bookingRepository
                .findByCode(code)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with id: " + code));
        Long userId = bookingEntity.getUserId();
        UserDto userDto = userClient.findById(userId);
        AuthDto authDto = authClient.findById(userId);
        return BookingDetail
                .builder()
                .booking(bookingEntity)
                .userDto(userDto)
                .authDto(authDto)
                .deposit(bookingEntity.getPrice())
                .tempTotalPrice(bookingEntity.getTotalPrice())
                .realTotalPrice(calculateRealTotalPrice(bookingEntity.getId()))
                .build();
    }

    public BigDecimal calculateRealTotalPrice(Long bookingId) {
        Optional<OrderEntity> orderEntityOptional = orderService.findByBookingId(bookingId);
        if (orderEntityOptional.isEmpty()) return null;
        OrderEntity orderEntity = orderEntityOptional.get();
        return orderEntity.getFee();
    }

    public Optional<BookingEntity> findByLicensePlate(String licensePlate) {
        return bookingRepository.findByLicensePlate(licensePlate);
    }

    public BigDecimal totalBookingPriceToday(List<Long> parkingLotIds) {
        return bookingRepository.totalBookingPriceToday(parkingLotIds);
    }
}

