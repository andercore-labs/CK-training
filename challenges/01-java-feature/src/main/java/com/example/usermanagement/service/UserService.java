package com.example.usermanagement.service;

import com.example.usermanagement.dto.PagedUsersResponse;
import com.example.usermanagement.dto.UserDto;
import com.example.usermanagement.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Service
public class UserService implements UserUseCase {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public PagedUsersResponse<UserDto> getUsers(Pageable pageable) {
        Objects.requireNonNull(pageable, "pageable must not be null");
        var page = userRepository.findAll(pageable);
        var content = page.getContent().stream()
                .map(u -> new UserDto(u.getId(), u.getEmail(), u.getName(), u.getCreatedAt()))
                .toList();
        return new PagedUsersResponse<>(content, page.getTotalElements(), page.getTotalPages(), page.getNumber());
    }

    @Override
    public Optional<UserDto> getUserById(Long id) {
        Objects.requireNonNull(id, "id must not be null");
        return userRepository.findById(id)
                .map(u -> new UserDto(u.getId(), u.getEmail(), u.getName(), u.getCreatedAt()));
    }
}
