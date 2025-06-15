package com.example.parking_lot_service.entity;

import com.example.parking_lot_service.enums.ParkingLotStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "parking_lot")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingLotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long ownerId;

    private String name;

    @Column(columnDefinition = "TEXT")
    private String address;

    private BigDecimal latitude;
    private BigDecimal longitude;

    private Integer totalSlots;

    private BigDecimal pricePerHour;

    @Enumerated(EnumType.STRING)
    private ParkingLotStatus status; // ACTIVE, INACTIVE, PENDING_VERIFICATION

    private Boolean verified = false;

    private Date createdAt;
    private Date updatedAt;
}