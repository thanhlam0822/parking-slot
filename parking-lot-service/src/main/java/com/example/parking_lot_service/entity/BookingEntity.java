package com.example.parking_lot_service.entity;

import com.example.parking_lot_service.enums.BookingStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking")
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class BookingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    private Long userId;

    private Long parkingLotId;

    private LocalDateTime timeStartOrder;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    private LocalDateTime time;

    private Integer duration;

    private BigDecimal price;
    private BigDecimal totalPrice;
    private String licensePlate;
    private String txnRef;
}
