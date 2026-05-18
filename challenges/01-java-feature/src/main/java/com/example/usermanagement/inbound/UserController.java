package com.example.usermanagement.inbound;

import com.example.usermanagement.application.PagedResponse;
import com.example.usermanagement.application.UserService;
import com.example.usermanagement.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private static final int MAX_PAGE_SIZE = 100;

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @GetMapping
    public ResponseEntity<?> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (size > MAX_PAGE_SIZE) {
            return ResponseEntity.badRequest().body(new ErrorDto("size must be <= 100"));
        }
        var entityPage = userService.getUsers(page, size);
        var dtos = entityPage.content().stream().map(userMapper::toDto).toList();
        return ResponseEntity.ok(new PagedResponse<>(dtos, entityPage.totalElements(), entityPage.totalPages(), entityPage.currentPage()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
        var user = userService.getUser(new UserId(id));
        return ResponseEntity.ok(userMapper.toDto(user));
    }
}
