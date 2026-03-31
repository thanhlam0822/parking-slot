package com.example.parking_lot_service.dto.response.booking;

import com.example.parking_lot_service.enums.BookingStatus;

import java.time.LocalDateTime;

public interface GetBookingByStatusProjection {
    @SuppressWarnings("unused")
    LocalDateTime getTimeStartOrder();

    @SuppressWarnings("unused")
    String getName();

    @SuppressWarnings("unused")
    String getCode();

    @SuppressWarnings("unused")
    String getTxnRef();

    @SuppressWarnings("unused")
    BookingStatus getStatus();

    @SuppressWarnings("unused")
    LocalDateTime getTimeEndOrder();

    @SuppressWarnings("unused")
    String getAddress();

    @SuppressWarnings("unused")
    Long getParkingLotId();
}
