package com.andercore.usermgmt.controller;

import com.andercore.usermgmt.model.User;
import com.andercore.usermgmt.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // TODO (CKT-2): Add pagination. This endpoint should accept `page` and `size`
    // query params and return a paginated response with metadata.
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }
}
