package com.example.auth_service.repository;

import com.example.auth_service.entity.AuthEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuthRepository extends JpaRepository<AuthEntity, Long> {
    AuthEntity findByEmail(String email);

    List<AuthEntity> findByIdIn(List<Long> ids);

    Boolean existsByEmail(String email);
}