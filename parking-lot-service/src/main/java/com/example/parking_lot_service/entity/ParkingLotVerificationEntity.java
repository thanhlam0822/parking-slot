package com.example.parking_lot_service.entity;

import com.example.parking_lot_service.enums.VerificationStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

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

    private Date verifiedAt;
}