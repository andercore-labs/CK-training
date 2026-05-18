package com.example.usermanagement.domain.exception;

import com.example.usermanagement.domain.UserId;

public class UserNotFoundException extends DomainException {
    public UserNotFoundException(UserId id) {
        super("User not found: " + id.value());
    }

    @Override
    public String userFriendlyMessage() {
        return "The requested user does not exist.";
    }
}
