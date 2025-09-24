package com.example.vnpay_service.service;

import com.example.vnpay_service.dto.request.booking_payment_transaction.CreateBookingPaymentRequestDto;
import com.example.vnpay_service.entity.BookingPaymentTransactionEntity;
import com.example.vnpay_service.enums.PaymentStatus;
import com.example.vnpay_service.repository.BookingPaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingPaymentTransactionService {
    private final BookingPaymentTransactionRepository repository;

    public void createBookingPaymentTransaction(CreateBookingPaymentRequestDto requestDto, Long userId) {
        BookingPaymentTransactionEntity entity = BookingPaymentTransactionEntity
                .builder()
                .userId(userId)
                .parkingLotId(requestDto.getParkingLotId())
                .timeStartOrder(requestDto.getTimeStartOrder())
                .duration(requestDto.getDuration())
                .price(requestDto.getPrice())
                .paymentStatus(PaymentStatus.PENDING)
                .txnRef(requestDto.getTxnRef())
                .licensePlate(requestDto.getLicensePlate())
                .build();
        repository.save(entity);
    }

    public Optional<BookingPaymentTransactionEntity> findByTxnRef(String txnRef) {
        return repository.findByTxnRef(txnRef);
    }

    public void updateBookingPaymentTransactionStatus(BookingPaymentTransactionEntity entity,
                                                      PaymentStatus status) {
        entity.setPaymentStatus(status);
        repository.save(entity);
    }
}
