package com.example.parking_lot_service.dto.response.auth;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class AuthDto {
    private Long id;
    private String email;
}
