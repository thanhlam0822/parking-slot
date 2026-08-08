package com.example.user_service.dto.response.user;

import com.example.user_service.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    private Long id;
    private Long authId;
    private String name;
    private String phoneNumber;
    private LocalDate birthday;
    private Gender gender;
    private String address;
    private String avatarUrl;
}