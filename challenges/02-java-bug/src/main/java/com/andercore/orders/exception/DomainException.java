package com.andercore.orders.exception;

public abstract class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }

    public abstract String userFriendlyMessage();
}
