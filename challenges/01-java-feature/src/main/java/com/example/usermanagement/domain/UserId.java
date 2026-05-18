package com.example.usermanagement.domain;

import java.util.Objects;

public record UserId(Long value) {
    public UserId {
        Objects.requireNonNull(value, "UserId must not be null");
    }
}
