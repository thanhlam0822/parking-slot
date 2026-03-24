package com.example.user_service.entity;


import com.example.user_service.enums.Gender;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String phoneNumber;
    private LocalDate birthday;
    @Enumerated(EnumType.STRING)
    private Gender gender;
    private String address;
    private String avatarUrl;
    @Column(name = "auth_id", nullable = false)
    private Long authId;
}
