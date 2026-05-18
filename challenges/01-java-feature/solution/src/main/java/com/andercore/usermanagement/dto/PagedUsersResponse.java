package com.andercore.usermanagement.dto;

import com.andercore.usermanagement.domain.User;
import org.springframework.data.domain.Page;

import java.util.List;

public record PagedUsersResponse(
        List<User> content,
        long totalElements,
        int totalPages,
        int currentPage
) {
    public static PagedUsersResponse from(Page<User> page) {
        return new PagedUsersResponse(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber()
        );
    }
}
