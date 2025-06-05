package com.example.user_service.dto.request;

import com.example.user_service.enums.Gender;
import com.example.user_service.enums.Role;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SaveUserRequestDto {
    private String password;
    private String name;
    private String email;
    private String phoneNumber;
    private LocalDate birthday;
    private Gender gender;
    private Role role;
    private String address;
    private String avatarUrl;
}
