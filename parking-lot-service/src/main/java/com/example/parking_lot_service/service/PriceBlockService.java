package com.example.parking_lot_service.service;

import com.example.parking_lot_service.dto.request.price_block.GetPriceInfoRequestDto;
import com.example.parking_lot_service.entity.ParkingLotEntity;
import com.example.parking_lot_service.entity.PriceBlockEntity;
import com.example.parking_lot_service.repository.PriceBlockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PriceBlockService {

    private PriceBlockRepository repository;
    private ParkingLotService parkingLotService;

    @Autowired
    public PriceBlockService(@Lazy PriceBlockRepository repository,
                             @Lazy ParkingLotService parkingLotService) {
        this.repository = repository;
        this.parkingLotService = parkingLotService;
    }

    public Map<String, BigDecimal> getPriceInfoWhenBooking(GetPriceInfoRequestDto requestDto) {
        Long parkingLotId = requestDto.getParkingLotId();
        LocalDateTime bookingEnd = requestDto.getBookingStart().plusMinutes(requestDto.getDuration());
        ParkingLotEntity parkingLotEntity = parkingLotService.findById(parkingLotId);
        BigDecimal totalFee = calculateSumParkingFee(requestDto.getBookingStart(), bookingEnd, parkingLotId, parkingLotEntity.getPriceDefault());
        BigDecimal depositFee = calculateFeeWhenDeposit(totalFee);
        return Map.of(
                "totalFee", totalFee, "depositFee", depositFee
        );
    }

    public BigDecimal calculateFeeWhenDeposit(BigDecimal totalFee) {
        return totalFee.multiply(BigDecimal.valueOf(0.8)).setScale(0, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateSumParkingFee(
            LocalDateTime bookingStart,
            LocalDateTime bookingEnd,
            Long parkingLotId,
            BigDecimal defaultPrice) {
        List<PriceBlockEntity> blocks = findByParkingLotId(parkingLotId);

        Map<LocalTime, BigDecimal> priceMap = blocks.stream()
                .collect(Collectors.toMap(
                        PriceBlockEntity::getStartTime,
                        PriceBlockEntity::getPriceUnit
                ));

        BigDecimal total = BigDecimal.ZERO;

        LocalDateTime current = bookingStart.truncatedTo(ChronoUnit.HOURS);

        while (current.isBefore(bookingEnd)) {
            LocalDateTime nextHour = current.plusHours(1);

            LocalDateTime blockStart = current.isBefore(bookingStart) ? bookingStart : current;
            LocalDateTime blockEnd = nextHour.isAfter(bookingEnd) ? bookingEnd : nextHour;

            long minutes = Duration.between(blockStart, blockEnd).toMinutes();

            BigDecimal priceUnit = priceMap.getOrDefault(current.toLocalTime(), defaultPrice);

            BigDecimal fee = priceUnit
                    .multiply(BigDecimal.valueOf(minutes))
                    .divide(BigDecimal.valueOf(60), RoundingMode.HALF_UP);

            total = total.add(fee);
            current = nextHour;
        }

        return total;
    }

    List<PriceBlockEntity> findByParkingLotId(Long parkingLotId) {
        return repository.findByParkingLotId(parkingLotId);
    }
}
