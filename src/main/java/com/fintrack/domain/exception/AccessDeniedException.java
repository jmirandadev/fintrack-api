package com.fintrack.domain.exception;

public class AccessDeniedException extends DomainException {

    public AccessDeniedException() {
        super("No tienes permiso para acceder a este recurso");
    }

    public AccessDeniedException(String message) {
        super(message);
    }
}