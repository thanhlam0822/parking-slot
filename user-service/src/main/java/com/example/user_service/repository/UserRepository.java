package com.example.user_service.repository;

import com.example.user_service.core.BaseRepository;
import com.example.user_service.entity.UserEntity;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends BaseRepository<UserEntity> {
    UserEntity findByEmail(String email);
}
