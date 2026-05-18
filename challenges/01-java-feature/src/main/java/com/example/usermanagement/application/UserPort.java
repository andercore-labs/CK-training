package com.example.usermanagement.application;

import com.example.usermanagement.domain.UserEntity;
import com.example.usermanagement.domain.UserId;

import java.util.Optional;

public interface UserPort {
    Optional<UserEntity> findById(UserId id);
    PagedResponse<UserEntity> findAll(int page, int size);
}
