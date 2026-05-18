package com.andercore.orders.exception;

public class OrderValidationException extends DomainException {
    public OrderValidationException(String message) {
        super(message);
    }

    @Override
    public String userFriendlyMessage() {
        return getMessage();
    }
}
