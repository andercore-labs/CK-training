package com.example.usermanagement.dto;

import java.time.Instant;

public record UserDto(Long id, String email, String name, Instant createdAt) {}
