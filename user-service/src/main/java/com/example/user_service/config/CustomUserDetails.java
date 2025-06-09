package com.example.user_service.config;

import com.example.user_service.enums.Gender;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;


@Setter
@Getter
@Builder
@ToString
public class CustomUserDetails {
    private Long userId;
    private String role;
    private String name;
    private String email;
    private String phoneNumber;
    private LocalDate birthday;

    private Gender gender;

    private String address;
    private String avatarUrl;
}
