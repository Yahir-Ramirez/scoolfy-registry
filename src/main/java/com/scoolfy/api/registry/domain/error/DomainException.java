package com.scoolfy.api.registry.domain.error;

public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}
