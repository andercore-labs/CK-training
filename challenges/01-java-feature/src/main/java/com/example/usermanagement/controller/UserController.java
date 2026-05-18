package com.example.usermanagement.controller;

import com.example.usermanagement.dto.PagedUsersResponse;
import com.example.usermanagement.dto.UserDto;
import com.example.usermanagement.exception.UserNotFoundException;
import com.example.usermanagement.exception.ValidationException;
import com.example.usermanagement.service.UserUseCase;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    private static final int MAX_PAGE_SIZE = 100;

    private final UserUseCase userUseCase;

    public UserController(UserUseCase userUseCase) {
        this.userUseCase = userUseCase;
    }

    @GetMapping
    public ResponseEntity<PagedUsersResponse<UserDto>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (size > MAX_PAGE_SIZE) {
            throw new ValidationException("size must not exceed " + MAX_PAGE_SIZE);
        }
        var pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(userUseCase.getUsers(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        return userUseCase.getUserById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}
