package com.example.parking_lot_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "parking_lot_graph")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingLotGraphEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long parkingLotId;
    @Column(columnDefinition = "LONGTEXT")
    private String graphJson;
}
