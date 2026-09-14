package com.example.parking_lot_service.service;

import com.example.parking_lot_service.dto.request.parking_lot_verification.VerifyParkingLotRequestDto;
import com.example.parking_lot_service.dto.response.parking_lot.ParkingLotVerificationStatsResponse;
import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.entity.ParkingLotVerificationEntity;
import com.example.parking_lot_service.enums.ParkingLotStatus;
import com.example.parking_lot_service.enums.VerificationStatus;
import com.example.parking_lot_service.repository.ParkingLotVerificationRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.ws.rs.NotFoundException;
import org.apache.commons.lang.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
public class ParkingLotVerificationService {
    private static final String NOT_FOUND_VERIFICATION = "not found verification";
    private final ParkingLotVerificationRepository repository;
    private final ParkingLotService parkingLotService;

    public ParkingLotVerificationService(@Lazy ParkingLotVerificationRepository repository,
                                         @Lazy ParkingLotService parkingLotService) {
        this.repository = repository;
        this.parkingLotService = parkingLotService;
    }

    public void create(Long parkingLotId) {
        repository.save(ParkingLotVerificationEntity
                .builder()
                .parkingLotId(parkingLotId)
                .status(VerificationStatus.PENDING)
                .build());
    }

    @Transactional
    public void approve(VerifyParkingLotRequestDto request, Long adminId) {
        ParkingLotEntity parkingLot = loadAndValidate(
                request.getParkingLotId(), request.getVerificationId());

        parkingLot.setStatus(ParkingLotStatus.ACTIVE);
        parkingLotService.updateParkingLot(parkingLot);

        updateVerificationStatus(
                request.getVerificationId(),
                VerificationStatus.APPROVED,
                null,
                adminId
        );
    }

    @Transactional
    public void reject(VerifyParkingLotRequestDto request, Long adminId) {
        if(StringUtils.isEmpty(request.getNote())) {
            throw new IllegalArgumentException("Lý do từ chối không được bỏ trống!");
        }
        ParkingLotEntity parkingLot = loadAndValidate(
                request.getParkingLotId(), request.getVerificationId());

        parkingLot.setStatus(ParkingLotStatus.INACTIVE);
        parkingLotService.updateParkingLot(parkingLot);

        updateVerificationStatus(
                request.getVerificationId(),
                VerificationStatus.REJECTED,
                request.getNote(),
                adminId
        );
    }

    private ParkingLotEntity loadAndValidate(Long parkingLotId, Long verificationId) {
        ParkingLotEntity parkingLot = parkingLotService.findById(parkingLotId);
        if (parkingLot == null) {
            throw new EntityNotFoundException(
                    "Không tìm thấy bãi đỗ với ID: " + parkingLotId);
        }

        if (parkingLot.getStatus() != ParkingLotStatus.PENDING_VERIFICATION) {
            throw new IllegalStateException(
                    "Bãi đỗ #" + parkingLotId + " đang ở trạng thái "
                            + parkingLot.getStatus() + ", không thể duyệt");
        }

        ParkingLotVerificationEntity verification =
                findById(verificationId);
        if (verification == null) {
            throw new EntityNotFoundException(
                    "Không tìm thấy yêu cầu xác minh ID: " + verificationId);
        }

        if (verification.getStatus() != VerificationStatus.PENDING) {
            throw new IllegalStateException(
                    "Yêu cầu xác minh #" + verificationId + " đã được xử lý trước đó");
        }

        return parkingLot;
    }

    private void updateVerificationStatus(Long verificationId,
                                          VerificationStatus status,
                                          String note,
                                          Long adminId) {
        ParkingLotVerificationEntity verification =
                findById(verificationId);

        verification.setStatus(status);
        verification.setNote(note);
        verification.setAdminId(adminId);
        verification.setVerifiedAt(new Date());
        repository.save(verification);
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
