package com.example.auth_service.repository;

import com.example.auth_service.entity.AuthEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuthRepository extends JpaRepository<AuthEntity, Long> {
    AuthEntity findByEmail(String email);

    List<AuthEntity> findByIdIn(List<Long> ids);

    Boolean existsByEmail(String email);

    @Query(value = """
            SELECT count(*)
                FROM auth a
                WHERE a.created_at >= :startOfDay AND a.created_at < :endOfDay AND a.role = 'OWNER'
            """, nativeQuery = true)
    Long getTotalOwnerRegister(@Param("startOfDay") LocalDateTime startOfDay,
                               @Param("endOfDay") LocalDateTime endOfDay);
}