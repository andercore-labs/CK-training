package com.example.usermanagement.application;

import java.util.List;

public record PagedResponse<T>(
    List<T> content,
    long totalElements,
    int totalPages,
    int currentPage
) {}
