package com.fintrack.domain.exception;

public class DuplicateResourceException extends DomainException {

    public DuplicateResourceException(String resource, String field, Object value) {
        super(resource + " ya existe con " + field + ": " + value);
    }
}