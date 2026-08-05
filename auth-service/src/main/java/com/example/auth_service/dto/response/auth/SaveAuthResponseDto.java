package com.example.auth_service.dto.response.auth;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class SaveAuthResponseDto {
    private Long authId;
    private String name;
    private String phoneNumber;
    private LocalDate birthday;
    private String gender;
    private String address;
    private String avatarUrl;
}
