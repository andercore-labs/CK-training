package com.andercore.usermgmt.model;

import java.util.List;
import java.util.Objects;

public record PageResult<T>(
        List<T> content,
        long totalElements,
        int totalPages,
        int currentPage
) {
    public PageResult {
        Objects.requireNonNull(content, "content must not be null");
        content = List.copyOf(content);
    }
}
