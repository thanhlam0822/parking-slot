package com.example.parking_lot_service.dto.response.booking;

import com.example.parking_lot_service.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface BookingDetail {
    @SuppressWarnings("unused")
    Long getId();

    @SuppressWarnings("unused")
    String getCode();

    @SuppressWarnings("unused")
    LocalDateTime getCreatedTime();

    @SuppressWarnings("unused")
    BookingStatus getStatus();

    @SuppressWarnings("unused")
    String getUserName();

    @SuppressWarnings("unused")
    String getEmail();
//    SELECT b.time   AS createdTime,
//    b.code   AS code,
//    b.status AS status,
//    u.name   as userName,
//    a.email  as email
//    FROM booking b
//    JOIN users u ON b.user_id = u.id
//    JOIN auth a ON b.user_id = a.id
//    WHERE b.user_id = :userId
}
