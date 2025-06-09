package com.example.auth_service.dto.request.auth;

import com.example.auth_service.enums.Role;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SaveAuthRequestDto {
    private String email;
    private String password;
    private Role role;
    private String name;
    private String phoneNumber;
    private LocalDate birthday;
    private String gender;
    private String address;
    private String avatarUrl;
}
