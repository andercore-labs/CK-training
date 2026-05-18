package com.andercore.usermgmt.controller;

import java.util.List;

public record PagedResponse<T>(
    List<T> content,
    long totalElements,
    int totalPages,
    int currentPage
) {}
