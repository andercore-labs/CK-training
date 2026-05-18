package com.example.usermanagement.exception;

public class ValidationException extends DomainException {
    public ValidationException(String message) {
        super(message);
    }

    @Override
    public String userFriendlyMessage() {
        return getMessage();
    }
}
