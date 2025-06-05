package com.example.auth_service.dto.request.auth;

import com.example.auth_service.enums.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaveAuthRequestDto {
    private String email;
    private String password;
    private Role role;
}
