package com.smk.rolesmodelservice.exception_handling.exception;

public class SecurityException extends RuntimeException{
    public SecurityException(String message) {
        super(message);
    }

    public SecurityException(String message, Throwable cause) {
        super(message, cause);
    }
}
