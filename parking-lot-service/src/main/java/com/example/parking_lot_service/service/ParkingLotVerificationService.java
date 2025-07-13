package com.example.parking_lot_service.service;

import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.entity.ParkingLotVerificationEntity;
import com.example.parking_lot_service.enums.VerificationStatus;
import com.example.parking_lot_service.repository.ParkingLotVerificationRepository;
import jakarta.ws.rs.NotFoundException;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ParkingLotVerificationService {
    private static final String NOT_FOUND_VERIFICATION = "not found verification";
    private final ParkingLotVerificationRepository repository;
    private final ParkingSlotService parkingSlotService;
    private final ParkingLotService parkingLotService;

    public ParkingLotVerificationService(@Lazy ParkingLotVerificationRepository repository,
                                         @Lazy ParkingSlotService parkingSlotService,
                                         @Lazy ParkingLotService parkingLotService) {
        this.repository = repository;
        this.parkingSlotService = parkingSlotService;
        this.parkingLotService = parkingLotService;
    }

    public void create(Long parkingLotId) {
        repository.save(ParkingLotVerificationEntity
                .builder()
                .parkingLotId(parkingLotId)
                .status(VerificationStatus.PENDING)
                .build());
    }

    //Update to Role OWNER for this
    public void verifyParkingLot(Long parkingLotId, Long verificationId) {
        ParkingLotEntity parkingLotEntity = parkingLotService.findById(parkingLotId);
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

    public List<ParkingLotVerificationEntity> findByParkingLotIds(List<Long> parkingLotIds) {
        return repository.findByParkingLotIdIn(parkingLotIds);
    }
}
