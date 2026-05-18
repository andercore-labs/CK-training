package com.example.usermanagement.dto;

import java.util.List;

public record PagedUsersResponse<T>(
        List<T> content,
        long totalElements,
        int totalPages,
        int currentPage
) {}
