package com.example.parking_lot_service.service;

import com.example.parking_lot_service.client.UserClient;
import com.example.parking_lot_service.dto.request.parking_lot.CreateParkingLotRequestDto;
import com.example.parking_lot_service.dto.request.parking_lot.GetParkingLotsRequestDto;
import com.example.parking_lot_service.dto.response.parking_lot.ApprovalParkingLotDetail;
import com.example.parking_lot_service.dto.response.parking_lot.ParkingLotDetailDto;
import com.example.parking_lot_service.dto.response.parking_lot.ParkingLotDto;
import com.example.parking_lot_service.dto.response.parking_lot.ParkingLotVerificationResponse;
import com.example.parking_lot_service.dto.response.user.UserDto;
import com.example.parking_lot_service.entity.BookingEntity;
import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.entity.ParkingLotImageEntity;
import com.example.parking_lot_service.entity.ParkingLotVerificationEntity;
import com.example.parking_lot_service.enums.BookingStatus;
import com.example.parking_lot_service.enums.ParkingLotStatus;
import com.example.parking_lot_service.enums.VerificationStatus;
import com.example.parking_lot_service.repository.ParkingLotRepository;
import jakarta.ws.rs.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ParkingLotService {
    private static final String NOT_FOUND_PARKING_LOT = "Parking lot not found";
    private ParkingLotRepository repository;
    private ParkingLotVerificationService parkingLotVerificationService;
    private UserClient userClient;
    private PriceBlockService priceBlockService;
    private BookingService bookingService;
    private OrderService orderService;
    private FileStorageService fileStorageService;
    private ParkingLotImageService parkingLotImageService;
    private ParkingLotRevenueService parkingLotRevenueService;

    @Autowired
    public ParkingLotService(@Lazy ParkingLotRepository repository,
                             @Lazy ParkingLotVerificationService parkingLotVerificationService,
                             @Lazy UserClient userClient,
                             @Lazy PriceBlockService priceBlockService,
                             @Lazy BookingService bookingService,
                             @Lazy OrderService orderService,
                             @Lazy FileStorageService fileStorageService,
                             @Lazy ParkingLotImageService parkingLotImageService,
                             @Lazy ParkingLotRevenueService parkingLotRevenueService) {
        this.repository = repository;
        this.parkingLotVerificationService = parkingLotVerificationService;
        this.userClient = userClient;
        this.priceBlockService = priceBlockService;
        this.bookingService = bookingService;
        this.orderService = orderService;
        this.fileStorageService = fileStorageService;
        this.parkingLotImageService = parkingLotImageService;
        this.parkingLotRevenueService = parkingLotRevenueService;
    }

    @Transactional
    public ParkingLotEntity create(CreateParkingLotRequestDto requestDto, Long userId) {
        int totalSlots = requestDto.getTotalSlots();
        ParkingLotEntity saved = repository.save(ParkingLotEntity
                .builder()
                .ownerId(userId)
                .name(requestDto.getName())
                .address(requestDto.getAddress())
                .latitude(requestDto.getLatitude())
                .longitude(requestDto.getLongitude())
                .capacity(totalSlots)
                .available(totalSlots)
                .priceDefault(requestDto.getPricePerHour())
                .status(ParkingLotStatus.PENDING_VERIFICATION)
                .createdAt(new Date())
                .build());

        List<MultipartFile> files = requestDto.getImages();
        if (files != null && !files.isEmpty()) {
            for (MultipartFile file : files) {
                if (file != null && !file.isEmpty()) {
                    String imageUrl = fileStorageService.storeFile(file, "parking-lots");
                    parkingLotImageService.save(ParkingLotImageEntity.builder()
                            .parkingLotId(saved.getId())
                            .imageUrl(imageUrl)
                            .createdAt(new Date())
                            .build());
                }
            }
        }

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

    public List<ParkingLotEntity> getParkingLots(BigDecimal latitude, BigDecimal longitude) {
        return repository.getNearestParkingLots(
                latitude,
                longitude
        );
    }

    public List<ParkingLotEntity> filterParkingLots(GetParkingLotsRequestDto requestDto) {
        return repository.filterParkingLots(
                requestDto.getKeyword(),
                requestDto.getLatitude(),
                requestDto.getLongitude()
        );
    }

    public void updateParkingLot(ParkingLotEntity parkingLotEntity) {
        repository.save(parkingLotEntity);
    }

    public Page<ParkingLotVerificationResponse> getParkingLotsByVerificationStatus(int page,
                                                                                   int size,
                                                                                   VerificationStatus verificationStatus,
                                                                                   String keyword) {
        Pageable pageable = PageRequest.of(page, size);

        Page<ParkingLotEntity> parkingLotEntityPage = repository.getParkingLotsByVerificationStatus(pageable,
                verificationStatus,
                keyword);

        List<Long> userIds = parkingLotEntityPage.getContent().stream()
                .map(ParkingLotEntity::getOwnerId)
                .toList();

        List<Long> parkingLotIds = parkingLotEntityPage.getContent().stream()
                .map(ParkingLotEntity::getId)
                .toList();

        Map<Long, UserDto> mapUserInfo = userClient.findByIdIn(userIds).stream()
                .collect(Collectors.toMap(
                        UserDto::getId,
                        Function.identity()
                ));

        Map<Long, ParkingLotVerificationEntity> mapParkingLotVerification = parkingLotVerificationService
                .findByParkingLotIds(parkingLotIds)
                .stream()
                .collect(Collectors.toMap(
                        ParkingLotVerificationEntity::getParkingLotId,
                        parkingLotVerificationEntity -> parkingLotVerificationEntity
                ));

        return parkingLotEntityPage
                .map(entity -> {
                    Long ownerId = entity.getOwnerId();
                    Long parkingLotId = entity.getId();

                    var verification = mapParkingLotVerification.get(parkingLotId);
                    var userInfo = mapUserInfo.get(ownerId);

                    return ParkingLotVerificationResponse.builder()
                            .id(verification != null ? verification.getId() : null)
                            .parkingLotId(parkingLotId)
                            .parkingLotName(entity.getName())
                            .parkingLotAddress(entity.getAddress())
                            .ownerName(userInfo != null ? userInfo.getName() : "N/A")
                            .createdDate(entity.getCreatedAt())
                            .status(verification != null ? verification.getStatus() : null)
                            .build();
                });
    }

    public Integer getAvailableSlots(Long id) {
        return repository.getAvailableSlots(id);
    }

    @Transactional
    public void decreaseAvailableSlots(Long id) {
        repository.decreaseAvailableSlots(id);
    }

    @Transactional
    public void incrementAvailable(Long id) {
        repository.incrementAvailable(id);
    }

    public ParkingLotDetailDto getParkingLotDetail(Long parkingLotId) {
        Optional<ParkingLotEntity> detailOptional = repository.findById(parkingLotId);
        if (detailOptional.isEmpty()) {
            throw new NotFoundException("Parking lot detail not found");
        }
        ParkingLotEntity detail = detailOptional.get();
        return ParkingLotDetailDto
                .builder()
                .id(parkingLotId)
                .name(detail.getName())
                .address(detail.getAddress())
                .available(detail.getAvailable())
                .latitude(detail.getLatitude())
                .longitude(detail.getLongitude())
                .priceDefault(detail.getPriceDefault())
                .rate(5.0)
                .reviewCount(100L)
                .priceBlocks(priceBlockService.findByParkingLotId(parkingLotId))
                .build();
    }

    public ParkingLotDto.ParkingLotStat getParkingLotStats(Long ownerId) {
        List<ParkingLotEntity> parkingLots = repository.findByOwnerId(ownerId);
        List<Long> parkingLotIds = parkingLots.stream().map(ParkingLotEntity::getId).toList();

        int totalFreeSlots = parkingLots.stream()
                .mapToInt(ParkingLotEntity::getAvailable)
                .sum();
        int totalSlots = parkingLots.stream()
                .mapToInt(ParkingLotEntity::getCapacity)
                .sum();

        BigDecimal totalBookingPriceToday = bookingService.totalBookingPriceToday(parkingLotIds);
        BigDecimal totalOrderPriceToday = orderService.totalOrderPriceToday(parkingLotIds);
        Long totalTrafficInOut = orderService.totalTrafficInOut(parkingLotIds);

        return ParkingLotDto.ParkingLotStat.builder()
                .totalParkingLots(parkingLots.size())
                .totalParkingSlots(totalSlots)
                .totalFreeSlots(totalFreeSlots)
                .totalRevenue(totalBookingPriceToday.add(totalOrderPriceToday))
                .totalTraffic(totalTrafficInOut)
                .build();
    }

    public Page<ParkingLotEntity> getOwnerParkingLots(Long ownerId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        return repository.findByOwnerId(ownerId, pageable);
    }

    public Page<ParkingLotEntity> getMyActiveParkingLots(Long ownerId, int page, int size) {
        return findByStatus(ownerId, ParkingLotStatus.ACTIVE, page, size);
    }

    public Page<ParkingLotEntity> findByStatus(Long ownerId, ParkingLotStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return repository.findByOwnerIdAndStatus(ownerId, status, pageable);
    }

    public ApprovalParkingLotDetail getApprovalParkingLotDetail(Long parkingLotId) {
        ParkingLotEntity parkingLot = repository.findById(parkingLotId)
                .orElseThrow(() -> new RuntimeException("Bãi đỗ xe không tồn tại!"));

        ParkingLotVerificationEntity parkingLotVerification = parkingLotVerificationService
                .findByParkingLotId(parkingLotId);

        List<String> images = parkingLotImageService.findByParkingLotId(parkingLotId)
                .stream().map(ParkingLotImageEntity::getImageUrl).toList();

        Long ownerId = parkingLot.getOwnerId();
        Map<Long, UserDto> mapUserInfo = userClient
                .findByIdIn(List.of(ownerId)).stream()
                .collect(Collectors.toMap(
                        UserDto::getId,
                        Function.identity()
                ));
        var userInfo = mapUserInfo.get(ownerId);

        return ApprovalParkingLotDetail
                .builder()
                .parkingLotId(parkingLotId)
                .verificationId(parkingLotVerification.getId())
                .ownerName(userInfo != null ? userInfo.getName() : "N/A")
                .parkingLotName(parkingLot.getName())
                .verifyStatus(parkingLotVerification.getStatus())
                .parkingLotStatus(parkingLot.getStatus())
                .capacity(parkingLot.getCapacity())
                .availableSlots(parkingLot.getAvailable())
                .priceDefault(parkingLot.getPriceDefault())
                .address(parkingLot.getAddress())
                .createdAt(parkingLot.getCreatedAt())
                .updatedAt(parkingLot.getUpdatedAt())
                .lat(parkingLot.getLatitude())
                .lng(parkingLot.getLongitude())
                .images(images)
                .note(parkingLotVerification.getNote())
                .build();
    }

    @Transactional
    public void releaseSlots() {

        LocalDateTime fifteenMinsAgo = LocalDateTime.now().minusMinutes(15);
        List<BookingEntity> expiredBookings = bookingService
                .findByStatusAndTimeBefore(BookingStatus.PENDING_PAYMENT, fifteenMinsAgo);

        if (expiredBookings.isEmpty()) {
            return;
        }


        if (log.isDebugEnabled()) {
            List<Long> expiredBookingIds = expiredBookings.stream()
                    .map(BookingEntity::getId)
                    .toList();
        }

        expiredBookings.forEach(order -> order.setStatus(BookingStatus.CANCEL));
        bookingService.saveAll(expiredBookings);

        Map<Long, Long> slotsToReturnPerLot = expiredBookings.stream()
                .collect(Collectors.groupingBy(
                        BookingEntity::getParkingLotId,
                        Collectors.counting()
                ));

        List<Long> parkingLotIds = new ArrayList<>(slotsToReturnPerLot.keySet());
        List<ParkingLotEntity> parkingLots = repository.findAllByIdIn(parkingLotIds);

        for (ParkingLotEntity lot : parkingLots) {
            long slotsToReturn = slotsToReturnPerLot.get(lot.getId());
            int oldAvailable = lot.getAvailable();
            lot.setAvailable(oldAvailable + (int) slotsToReturn);
        }

        repository.saveAll(parkingLots);
        log.info("[Release Slots] Hoàn tất quá trình cập nhật trạng thái và giải phóng slot.");
    }

    public ParkingLotDto.SystemAdminStat getSystemAdminStat() {
        Long totalActiveParkingLot = repository.getTotalActiveParkingLot();
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
        BigDecimal totalRevenue = parkingLotRevenueService.getTotalRevenue(startOfDay, endOfDay);
        Long totalTransaction = parkingLotRevenueService.getTotalTransaction(startOfDay, endOfDay);
        return ParkingLotDto.SystemAdminStat.builder()
                .totalActiveParkingLot(totalActiveParkingLot)
                .totalRevenue(totalRevenue)
                .totalTransaction(totalTransaction)
                .build();
    }

    public List<ParkingLotEntity> getAllActiveParkingLots() {
        return repository.getAllActiveParkingLots();
    }
}
