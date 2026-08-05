package com.example.user_service.repository;

import com.example.user_service.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    List<UserEntity> findByIdIn(List<Long> ids);
    Optional<UserEntity> findByAuthId(Long authId);
    Boolean existsByPhoneNumber(String phoneNumber);
}
