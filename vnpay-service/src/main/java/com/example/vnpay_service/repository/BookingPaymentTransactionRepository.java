package com.example.vnpay_service.repository;

import com.example.vnpay_service.entity.BookingPaymentTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookingPaymentTransactionRepository extends JpaRepository<BookingPaymentTransactionEntity, Long> {
    @Query("SELECT b FROM BookingPaymentTransactionEntity b WHERE b.txnRef = :txnRef")
    Optional<BookingPaymentTransactionEntity> findByTxnRef(String txnRef);
}
