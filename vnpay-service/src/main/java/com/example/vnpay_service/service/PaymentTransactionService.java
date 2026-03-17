package com.example.vnpay_service.service;

import com.example.vnpay_service.entity.PaymentTransactionEntity;
import com.example.vnpay_service.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentTransactionService {
    private final PaymentTransactionRepository repository;

    public PaymentTransactionEntity save(PaymentTransactionEntity entity) {
        return repository.save(entity);
    }

    public Optional<PaymentTransactionEntity> findByTxnRef(String txnRef) {
        return repository.findByTxnRef(txnRef);
    }
}
