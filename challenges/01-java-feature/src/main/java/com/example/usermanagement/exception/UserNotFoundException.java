package com.example.usermanagement.exception;

public class UserNotFoundException extends DomainException {
    private final Long userId;

    public UserNotFoundException(Long userId) {
        super("User not found: " + userId);
        this.userId = userId;
    }

    @Override
    public String userFriendlyMessage() {
        return "User with id " + userId + " does not exist.";
    }
}
