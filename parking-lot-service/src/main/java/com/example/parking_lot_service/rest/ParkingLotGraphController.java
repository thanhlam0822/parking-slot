package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.entity.ParkingLotGraphEntity;
import com.example.parking_lot_service.service.ParkingLotGraphService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/parking-lot-graph")
public class ParkingLotGraphController {

    private final ParkingLotGraphService service;

    @PostMapping("/save-graph")
    public void saveGraph(@RequestBody ParkingLotGraphEntity graphEntity) {
        service.saveGraph(graphEntity);
    }

    @GetMapping("/find-by-parking-lot-id")
    public ResponseEntity<ParkingLotGraphEntity> findByParkingLotId(@RequestParam Long parkingLotId) {
        return ResponseEntity.ok(service.findByParkingLotId(parkingLotId));
    }
}
