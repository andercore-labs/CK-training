package com.example.usermanagement.inbound;

import com.example.usermanagement.domain.exception.DomainException;
import com.example.usermanagement.domain.exception.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorDto> handle(UserNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto(ex.userFriendlyMessage()));
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorDto> handle(DomainException ex) {
        return ResponseEntity.badRequest().body(new ErrorDto(ex.userFriendlyMessage()));
    }
}
