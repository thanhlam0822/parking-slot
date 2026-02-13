package com.example.parking_lot_service.utils;

import lombok.experimental.UtilityClass;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;

@UtilityClass
public class DateTimeUtils {
    public static LocalDateTime getStartOfCurrentWeek() {
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        return monday.atStartOfDay();
    }

    public static LocalDateTime getEndOfCurrentWeek() {
        return getStartOfCurrentWeek().plusWeeks(1);
    }
}
