package com.example.parking_lot_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "parking_lot_path")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingLotPathEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long parkingLotId;
    private String fromNode;
    private String toNode;
    private Double distance;
}
