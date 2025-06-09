package com.example.user_service.core;

import com.example.user_service.config.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
public abstract class BaseService<E extends BaseEntity, R extends BaseRepository<E>> {
    protected R repository;

    public E save(E entity) {
        if (entity == null) {
            return null;
        }

        preSave(entity);

        return repository.save(entity);
    }

    public void preSave(E entity) {
//        CustomUserDetails currentUser = getCurrentUser();
//
//        if (currentUser != null) {
//            entity.setCreatedByUserId(currentUser.getUserId());
//            entity.setUpdatedByUserId(currentUser.getUserId());
//        }

        entity.setCreatedTime(new Date());
        entity.setUpdatedTime(new Date());
    }

}
