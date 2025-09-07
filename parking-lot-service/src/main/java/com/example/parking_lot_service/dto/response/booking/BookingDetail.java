package com.example.parking_lot_service.dto.response.booking;

import com.example.parking_lot_service.dto.response.auth.AuthDto;
import com.example.parking_lot_service.dto.response.user.UserDto;
import com.example.parking_lot_service.entity.BookingEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@AllArgsConstructor
@Getter
@Setter
public class BookingDetail {
    private BookingEntity booking;
    private UserDto userDto;
    private AuthDto authDto;
}
