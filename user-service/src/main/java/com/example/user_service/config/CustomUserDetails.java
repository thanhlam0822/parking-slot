package com.example.user_service.config;

import com.example.user_service.entity.UserEntity;
import com.example.user_service.enums.Gender;
import com.example.user_service.enums.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


@Setter
@Getter
@Builder
public class CustomUserDetails implements UserDetails {
    private Long userId;
    private String password;
    private String name;
    private String email;
    private String phoneNumber;
    private LocalDate birthday;

    private Gender gender;

    private Role role;
    private String address;
    private String avatarUrl;

    public static CustomUserDetails fromEntity(UserEntity user) {
        return CustomUserDetails.builder()
                .name(user.getName())
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .password(user.getPassword())
                .avatarUrl(user.getAvatarUrl())
                .gender(user.getGender())
                .phoneNumber(user.getPhoneNumber())
                .birthday(user.getBirthday())
                .address(user.getAddress())
                .build();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + this.role.name()));
        return authorities;
    }

    @Override
    @JsonIgnore
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return name;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
