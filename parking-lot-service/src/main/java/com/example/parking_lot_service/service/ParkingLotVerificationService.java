package com.example.parking_lot_service.service;

import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.entity.ParkingLotVerificationEntity;
import com.example.parking_lot_service.enums.VerificationStatus;
import com.example.parking_lot_service.repository.ParkingLotVerificationRepository;
import jakarta.ws.rs.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class ParkingLotVerificationService {
    private static final String NOT_FOUND_VERIFICATION = "not found verification";
    private final ParkingLotVerificationRepository repository;
    private final ParkingSlotService parkingSlotService;
    private final ParkingLotService parkingLotService;

    public void create(Long parkingLotId) {
        repository.save(ParkingLotVerificationEntity
                .builder()
                .parkingLotId(parkingLotId)
                .status(VerificationStatus.PENDING)
                .build());
    }

    public void verifyParkingLot(Long parkingLotId, Long verificationId) {
        ParkingLotEntity parkingLotEntity = parkingLotService.findById(parkingLotId);
        parkingLotEntity.setVerified(true);
        updateVerificationStatus(verificationId, VerificationStatus.APPROVED);
        parkingSlotService.saveParkingSlotWhenCreateParkingSlot(
                parkingLotEntity.getTotalSlots(),
                parkingLotId);
    }

    public void rejectParkingLot(Long verificationId) {
        updateVerificationStatus(verificationId, VerificationStatus.REJECTED);
    }

    public void updateVerificationStatus(Long verificationId, VerificationStatus status) {
        ParkingLotVerificationEntity entity = findById(verificationId);
        entity.setStatus(status);
        entity.setVerifiedAt(new Date());
        repository.save(entity);
    }

    public ParkingLotVerificationEntity findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException(NOT_FOUND_VERIFICATION));
    }
}
