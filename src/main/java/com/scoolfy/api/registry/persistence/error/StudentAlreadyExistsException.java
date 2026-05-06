package com.scoolfy.api.registry.persistence.error;

import com.scoolfy.api.registry.domain.error.DomainException;

public class StudentAlreadyExistsException extends DomainException {
    public StudentAlreadyExistsException(String message) {
        super(message);
    }
}
