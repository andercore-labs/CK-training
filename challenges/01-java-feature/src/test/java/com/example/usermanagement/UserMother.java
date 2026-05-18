package com.example.usermanagement;

import com.example.usermanagement.application.PagedResponse;
import com.example.usermanagement.domain.UserEntity;
import com.example.usermanagement.domain.UserId;
import com.example.usermanagement.inbound.UserResponseDto;

import java.time.Instant;
import java.util.List;

public final class UserMother {

    public static final UserId ALICE_ID = new UserId(1L);
    public static final Instant ALICE_CREATED_AT = Instant.parse("2024-01-15T10:00:00Z");

    private UserMother() {}

    public static UserEntity alice() {
        return new UserEntity(ALICE_ID, "alice@example.com", "Alice", ALICE_CREATED_AT);
    }

    public static UserResponseDto aliceDto() {
        return new UserResponseDto(1L, "alice@example.com", "Alice", ALICE_CREATED_AT);
    }

    public static PagedResponse<UserEntity> singlePageOf(UserEntity user) {
        return new PagedResponse<>(List.of(user), 1L, 1, 0);
    }

    public static PagedResponse<UserEntity> emptyPage() {
        return new PagedResponse<>(List.of(), 0L, 0, 0);
    }

    public static PagedResponse<UserEntity> lastPageOf(UserEntity user, long totalElements, int totalPages, int currentPage) {
        return new PagedResponse<>(List.of(user), totalElements, totalPages, currentPage);
    }
}
