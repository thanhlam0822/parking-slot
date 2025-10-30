package com.example.parking_lot_service.rest;

import com.example.parking_lot_service.dto.request.parking_lot_path.SaveParkingLotPathRequestDto;
import com.example.parking_lot_service.service.ParkingLotPathService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/parking-lot-path")
@RequiredArgsConstructor
public class ParkingLotPathController {
    private final ParkingLotPathService service;

    @PostMapping("/save-paths")
    public void savePaths(@RequestBody List<SaveParkingLotPathRequestDto> paths) {
        service.savePaths(paths);
    }
}
