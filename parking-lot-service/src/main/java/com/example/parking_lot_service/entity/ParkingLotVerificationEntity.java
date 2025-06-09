package com.example.parking_lot_service.entity;

import com.example.parking_lot_service.enums.VerificationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "parking_lot_verification")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingLotVerificationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long parkingLotId;

    private Long adminId;

    @Enumerated(EnumType.STRING)
    private VerificationStatus status;

    @Column(columnDefinition = "TEXT")
    private String note;

    private LocalDateTime verifiedAt;
}