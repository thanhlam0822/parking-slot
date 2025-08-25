package com.example.parking_lot_service.service;

import com.example.parking_lot_service.entity.PriceBlockEntity;
import com.example.parking_lot_service.repository.PriceBlockRepository;
import lombok.RequiredArgsConstructor;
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

    private final PriceBlockRepository repository;

    public BigDecimal calculateFeeWhenDeposit(LocalDateTime bookingStart,
                                              LocalDateTime bookingEnd,
                                              Long parkingLotId,
                                              BigDecimal defaultPrice) {
        BigDecimal total = calculateSumParkingFee(bookingStart, bookingEnd, parkingLotId, defaultPrice);
        return total.multiply(BigDecimal.valueOf(0.8)).setScale(0, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateSumParkingFee(
            LocalDateTime bookingStart,
            LocalDateTime bookingEnd,
            Long parkingLotId,
            BigDecimal defaultPrice) {
        List<PriceBlockEntity> blocks = repository.findByParkingLotId(parkingLotId);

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
}
