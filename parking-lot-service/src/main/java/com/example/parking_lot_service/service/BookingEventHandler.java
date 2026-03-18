package com.example.parking_lot_service.service;

import com.example.parking_lot_service.dto.request.PaymentSuccessEventDto;
import com.example.parking_lot_service.dto.request.parking_lot_revenue.ParkingLotRevenueRequestDto;
import com.example.parking_lot_service.entity.BookingEntity;
import com.example.parking_lot_service.enums.BookingStatus;
import com.example.parking_lot_service.enums.RevenueType;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingEventHandler {
    private final ObjectMapper objectMapper;
    private final BookingService bookingService;
    private final ParkingLotRevenueService parkingLotRevenueService;

    @KafkaListener(topics = "deposit-succeeded-topic", groupId = "booking-service")
    public void handleDepositSucceeded(ConsumerRecord<String, PaymentSuccessEventDto> request) {
        try {
            PaymentSuccessEventDto eventDto =
                    objectMapper.convertValue(request.value(), PaymentSuccessEventDto.class);

            String txnRef = eventDto.getTxnRef();
            Optional<BookingEntity> booking = bookingService.findByTxnRef(txnRef);
            if (booking.isEmpty()) {
                log.warn("CẢNH BÁO: Nhận Kafka Event nhưng không tìm thấy Booking cho TxnRef: {}", txnRef);
                return;
            }

            BookingEntity bookingEntity = booking.get();
            if (bookingEntity.getStatus() == BookingStatus.SUCCESS
                    || bookingEntity.getStatus() == BookingStatus.COMPLETED) {
                log.info("Booking {} đã được xử lý từ trước.", txnRef);
                return;
            }

            if (bookingEntity.getStatus() == BookingStatus.CANCEL) {
                log.error("NGHIỆP VỤ LỖI: Khách đã thanh toán cho đơn {} nhưng bãi xe ĐÃ HỦY/THU HỒI SLOT do quá hạn 15 phút!", txnRef);
                return;
            }

            if (bookingEntity.getStatus() == BookingStatus.PENDING_PAYMENT) {
                bookingEntity.setStatus(BookingStatus.SUCCESS);
                bookingService.updateBooking(bookingEntity);
                bookingService.bookingSlot(bookingEntity.getTimeStartOrder(), bookingEntity.getId());

                //Lưu doanh thu
                ParkingLotRevenueRequestDto.SaveRevenueRequestDto saveRevenueRequestDto = ParkingLotRevenueRequestDto
                        .SaveRevenueRequestDto
                        .builder()
                        .parkingLotId(bookingEntity.getParkingLotId())
                        .txnRef(txnRef)
                        .revenueType(RevenueType.SLOT_DEPOSIT_FEE)
                        .amount(eventDto.getAmount())
                        .occurredAt(eventDto.getPaymentTime())
                        .build();
                parkingLotRevenueService.saveRevenue(saveRevenueRequestDto);

                log.info("Cập nhật thành công Booking {} -> SUCCESS", txnRef);
            }
        } catch (Exception e) {
            log.error("Lỗi Exception không xác định khi xử lý Kafka message cho Deposit", e);
        }
    }
}
