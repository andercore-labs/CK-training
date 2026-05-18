package com.example.usermanagement.service;

import com.example.usermanagement.dto.PagedUsersResponse;
import com.example.usermanagement.dto.UserDto;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface UserUseCase {
    PagedUsersResponse<UserDto> getUsers(Pageable pageable);
    Optional<UserDto> getUserById(Long id);
}
