package com.example.parking_lot_service.service;

import com.example.parking_lot_service.dto.request.parking_lot.CreateParkingLotRequestDto;
import com.example.parking_lot_service.dto.request.parking_lot.GetParkingLotsRequestDto;
import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.enums.ParkingLotStatus;
import com.example.parking_lot_service.repository.ParkingLotRepository;
import jakarta.ws.rs.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class ParkingLotService {
    private static final String NOT_FOUND_PARKING_LOT = "Parking lot not found";
    private ParkingLotRepository repository;
    private ParkingLotVerificationService parkingLotVerificationService;

    @Autowired
    public ParkingLotService(@Lazy ParkingLotRepository repository,
                             @Lazy ParkingLotVerificationService parkingLotVerificationService) {
        this.repository = repository;
        this.parkingLotVerificationService = parkingLotVerificationService;
    }

    //Update to Role OWNER for this
    public ParkingLotEntity create(CreateParkingLotRequestDto requestDto, Long userId) {
        int totalSlots = requestDto.getTotalSlots();
        ParkingLotEntity saved = repository.save(ParkingLotEntity
                .builder()
                .ownerId(userId)
                .name(requestDto.getName())
                .address(requestDto.getAddress())
                .latitude(requestDto.getLatitude())
                .longitude(requestDto.getLongitude())
                .totalSlots(totalSlots)
                .pricePerHour(requestDto.getPricePerHour())
                .status(ParkingLotStatus.PENDING_VERIFICATION)
                .verified(false)
                .createdAt(new Date())
                .build());
        parkingLotVerificationService.create(saved.getId());
        return saved;
    }

    public ParkingLotEntity getDetail(Long id) {
        return findById(id);
    }

    public ParkingLotEntity findById(Long id) {
        return repository.findById(id).orElseThrow(()
                -> new NotFoundException(NOT_FOUND_PARKING_LOT));
    }

    public Page<ParkingLotEntity> getParkingLots(GetParkingLotsRequestDto requestDto) {
        Pageable pageable = PageRequest.of(requestDto.getPage(), requestDto.getSize());
        return repository.getParkingLots(requestDto.getKeyword(),
                requestDto.getLatitude(),
                requestDto.getLongitude(),
                10000,
                pageable);
    }

    public void updateParkingLot(ParkingLotEntity parkingLotEntity) {
        repository.save(parkingLotEntity);
    }
}
