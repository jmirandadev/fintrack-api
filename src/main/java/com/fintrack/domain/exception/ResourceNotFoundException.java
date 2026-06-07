package com.fintrack.domain.exception;

public class ResourceNotFoundException extends DomainException {

    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " no encontrado con id: " + id);
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}