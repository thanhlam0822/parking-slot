package com.example.parking_lot_service.job;

import com.example.parking_lot_service.service.ParkingLotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ParkingLotJob {
    private final ParkingLotService parkingLotService;

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void releaseSlots() {
        parkingLotService.releaseSlots();
    }
}
