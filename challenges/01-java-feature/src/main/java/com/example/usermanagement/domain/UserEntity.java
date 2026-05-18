package com.example.usermanagement.domain;

import java.time.Instant;

public record UserEntity(UserId id, String email, String name, Instant createdAt) {}
