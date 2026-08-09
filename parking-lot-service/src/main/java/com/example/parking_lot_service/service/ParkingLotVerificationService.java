package com.example.parking_lot_service.service;

import com.example.parking_lot_service.dto.request.parking_lot_verification.VerifyParkingLotRequestDto;
import com.example.parking_lot_service.dto.response.parking_lot.ParkingLotVerificationStatsResponse;
import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.entity.ParkingLotVerificationEntity;
import com.example.parking_lot_service.enums.ParkingLotStatus;
import com.example.parking_lot_service.enums.VerificationStatus;
import com.example.parking_lot_service.repository.ParkingLotVerificationRepository;
import jakarta.ws.rs.NotFoundException;
import org.springframework.context.annotation.Lazy;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
public class ParkingLotVerificationService {
    private static final String NOT_FOUND_VERIFICATION = "not found verification";
    private final ParkingLotVerificationRepository repository;
    private final ParkingSlotService parkingSlotService;
    private final ParkingLotService parkingLotService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ParkingLotVerificationService(@Lazy ParkingLotVerificationRepository repository,
                                         @Lazy ParkingSlotService parkingSlotService,
                                         @Lazy ParkingLotService parkingLotService,
                                         @Lazy KafkaTemplate<String, Object> kafkaTemplate) {
        this.repository = repository;
        this.parkingSlotService = parkingSlotService;
        this.parkingLotService = parkingLotService;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void create(Long parkingLotId) {
        repository.save(ParkingLotVerificationEntity
                .builder()
                .parkingLotId(parkingLotId)
                .status(VerificationStatus.PENDING)
                .build());
    }

    //Update to Role OWNER for this
    public void verifyParkingLot(VerifyParkingLotRequestDto requestDto, Long adminId) {
        Long parkingLotId = requestDto.getParkingLotId();
        Long verificationId = requestDto.getVerificationId();
        ParkingLotEntity parkingLotEntity = parkingLotService.findById(parkingLotId);
        if (parkingLotEntity == null) return;
        kafkaTemplate.send("parking-lot.owner.updated", parkingLotEntity.getOwnerId());
        parkingLotEntity.setStatus(ParkingLotStatus.ACTIVE);
        parkingLotService.updateParkingLot(parkingLotEntity);
        updateVerificationStatus(verificationId, VerificationStatus.APPROVED, requestDto.getNote(), adminId);
    }

    public void rejectParkingLot(Long verificationId, String note, Long adminId) {
        updateVerificationStatus(verificationId, VerificationStatus.REJECTED, note, adminId);
    }

    public void updateVerificationStatus(Long verificationId,
                                         VerificationStatus status,
                                         String note,
                                         Long adminId) {
        ParkingLotVerificationEntity entity = findById(verificationId);
        entity.setStatus(status);
        entity.setVerifiedAt(new Date());
        entity.setNote(note);
        entity.setAdminId(adminId);
        repository.save(entity);
    }

    public ParkingLotVerificationEntity findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException(NOT_FOUND_VERIFICATION));
    }

    public List<ParkingLotVerificationEntity> findByParkingLotIds(List<Long> parkingLotIds) {
        return repository.findByParkingLotIdIn(parkingLotIds);
    }

    public ParkingLotVerificationStatsResponse getStats() {
        Date startOfDay = Date.from(
                LocalDate.now()
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
        );
        return repository.getVerificationStats(startOfDay);
    }

    public ParkingLotVerificationEntity findByParkingLotId(Long parkingLotId) {
        return repository.findByParkingLotId(parkingLotId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bản phê duyệt bãi đỗ xe !"));
    }
}
