package com.example.parking_lot_service.service;

import com.example.parking_lot_service.dto.request.parking_lot_revenue.ParkingLotRevenueRequestDto;
import com.example.parking_lot_service.dto.response.parking_lot.RevenueByMonthProjection;
import com.example.parking_lot_service.dto.response.parking_lot_revenue.ParkingLotRevenueResponseDto;
import com.example.parking_lot_service.entity.ParkingLotRevenueEntity;
import com.example.parking_lot_service.repository.ParkingLotRevenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ParkingLotRevenueService {
    private final ParkingLotRevenueRepository repository;

    public List<ParkingLotRevenueResponseDto.DailyRevenueResponse> getWeeklyRevenueForOwner(Long ownerId) {
        LocalDate monday = LocalDate.now().with(DayOfWeek.MONDAY);
        LocalDateTime startOfWeek = monday.atStartOfDay();
        LocalDateTime endOfWeek = startOfWeek.plusWeeks(1);
        List<ParkingLotRevenueRepository.DailyRevenueProjection> result =
                repository.getWeeklyRevenueForOwner(ownerId, startOfWeek, endOfWeek);

        Map<LocalDate, BigDecimal> revenueMap = result.stream()
                .collect(Collectors.toMap(
                        ParkingLotRevenueRepository.DailyRevenueProjection::getDay,
                        ParkingLotRevenueRepository.DailyRevenueProjection::getTotal
                ));

        List<ParkingLotRevenueResponseDto.DailyRevenueResponse> dailyList = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            BigDecimal amount = revenueMap.getOrDefault(date, BigDecimal.ZERO);

            dailyList.add(new ParkingLotRevenueResponseDto.DailyRevenueResponse(
                    date,
                    date.getDayOfWeek(),
                    amount
            ));
        }
        return dailyList;
    }

    public void saveRevenue(ParkingLotRevenueRequestDto.SaveRevenueRequestDto requestDto) {
        ParkingLotRevenueEntity revenueEntity = ParkingLotRevenueEntity
                .builder()
                .parkingLotId(requestDto.parkingLotId())
                .txnRef(requestDto.txnRef())
                .type(requestDto.revenueType())
                .amount(requestDto.amount())
                .occurredAt(requestDto.occurredAt())
                .createdAt(LocalDateTime.now())
                .build();
        repository.save(revenueEntity);
    }

    public BigDecimal getTotalRevenue(LocalDateTime startOfDay, LocalDateTime endOfDay) {
        return repository.getTotalRevenueBetween(startOfDay, endOfDay);
    }

    public Long getTotalTransaction(LocalDateTime startOfDay, LocalDateTime endOfDay) {
        return repository.getTotalTransaction(startOfDay, endOfDay);
    }

    public List<RevenueByMonthProjection> getRevenueByMonth() {
        return repository.getRevenueByMonth();
    }
}
