package com.example.usermanagement.mapper;

import com.example.usermanagement.domain.User;
import com.example.usermanagement.dto.UserDto;

import java.util.List;

// Retained as an interface contract; mapping is performed directly in UserService.
public interface UserMapper {
    UserDto toDto(User user);
    List<UserDto> toDtoList(List<User> users);
}
