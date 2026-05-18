package com.example.usermanagement.inbound;

import java.time.Instant;

public record UserResponseDto(Long id, String email, String name, Instant createdAt) {}
