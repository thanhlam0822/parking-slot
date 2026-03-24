package com.example.parking_lot_service.entity;

import com.example.parking_lot_service.enums.ParkingSlotStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "parking_slot")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSlotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long parkingLotId;

    private String slotCode; // e.g. A1, A2...

    @Enumerated(EnumType.STRING)
    private ParkingSlotStatus status; // FREE, OCCUPIED, RESERVED, UNAVAILABLE

    private String level; // optional, if multi-floor

    private Boolean isIotEnabled = false;

    private String macAddress;
}